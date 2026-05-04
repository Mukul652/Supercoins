package com.flipkart.SuperCoins.service;

import com.flipkart.SuperCoins.model.*;
import com.flipkart.SuperCoins.repository.TransactionRepository;

import java.util.List;
import java.util.UUID;

public class WalletService {

    private final TransactionRepository transactionRepository;

    public WalletService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void earnCoins(User user, String orderId, int orderAmount, int currentDay) {

        int coins = calculateCoins(user.getTier(), orderAmount);

        user.setLifetimeEarnedCoins(user.getLifetimeEarnedCoins() + coins);

        if (user.getTier() == Tier.REGULAR && user.getLifetimeEarnedCoins() >= 300) {
            user.setTier(Tier.PLUS);
        }

        CoinBatch batch = new CoinBatch(coins, currentDay + 30);
        user.getWallet().getBatches().addLast(batch);

        Transaction txn = new Transaction(
                UUID.randomUUID().toString(),
                user.getUserId(),
                orderId,
                coins,
                TransactionType.CREDIT,
                TransactionStatus.COMPLETED,
                currentDay,
                null
        );
        transactionRepository.save(user.getUserId(), txn);
    }

    private int calculateCoins(Tier tier, int amount) {

        int coins;

        if (tier == Tier.REGULAR) {
            coins = (amount / 100) * 2;
            return Math.min(coins, 50);
        } else {
            coins = (amount / 100) * 4;
            return Math.min(coins, 100);
        }
    }

    public int getBalance(User user, int currentDay) {
        expireCoins(user, currentDay);
        int total = 0;
        for (CoinBatch batch : user.getWallet().getBatches()) {
            total += batch.getCoins();
        }
        return total;
    }

    private void expireCoins(User user, int currentDay) {

        while (!user.getWallet().getBatches().isEmpty()) {

            CoinBatch batch = user.getWallet().getBatches().peekFirst();

            if (batch.getExpiryDay() > currentDay) {
                break;
            }

            user.getWallet().getBatches().pollFirst();

            Transaction txn = new Transaction(
                    java.util.UUID.randomUUID().toString(),
                    user.getUserId(),
                    null,
                    batch.getCoins(),
                    TransactionType.EXPIRY,
                    TransactionStatus.COMPLETED,
                    currentDay,
                    null
            );

            transactionRepository.save(user.getUserId(), txn);
        }
    }

    public void spendCoins(User user, String orderId, int coinsToSpend, int currentDay) {

        expireCoins(user, currentDay);

        int balance = getBalance(user, currentDay);

        if (balance < coinsToSpend) {

            Transaction txn = new Transaction(
                    java.util.UUID.randomUUID().toString(),
                    user.getUserId(),
                    orderId,
                    coinsToSpend,
                    TransactionType.DEBIT,
                    TransactionStatus.REJECTED,
                    currentDay,
                    null
            );

            transactionRepository.save(user.getUserId(), txn);

            throw new RuntimeException("Insufficient balance");
        }

        int remaining = coinsToSpend;
        List<CoinBatch> deductedBatches = new java.util.ArrayList<>();

        while (remaining > 0) {

            CoinBatch batch = user.getWallet().getBatches().peekFirst();

            if (batch.getCoins() <= remaining) {

                remaining -= batch.getCoins();

                deductedBatches.add(new CoinBatch(batch.getCoins(), batch.getExpiryDay()));

                user.getWallet().getBatches().pollFirst();

            } else {

                deductedBatches.add(new CoinBatch(remaining, batch.getExpiryDay()));

                batch.setCoins(batch.getCoins() - remaining);
                remaining = 0;
            }
        }

        Transaction txn = new Transaction(
                java.util.UUID.randomUUID().toString(),
                user.getUserId(),
                orderId,
                coinsToSpend,
                TransactionType.DEBIT,
                TransactionStatus.COMPLETED,
                currentDay,
                deductedBatches
        );

        transactionRepository.save(user.getUserId(), txn);
    }

    public void cancelOrder(User user, String orderId, int currentDay) {

        int refundAmount = 0;

        for (Transaction txn : transactionRepository.findByUser(user.getUserId())) {
            if (orderId.equals(txn.getOrderId())
                    && txn.getType() == TransactionType.DEBIT
                    && txn.getStatus() == TransactionStatus.COMPLETED) {

                refundAmount += txn.getAmount();
            }
        }

        if (refundAmount == 0) {
            return;
        }

        CoinBatch batch = new CoinBatch(refundAmount, currentDay + 30);
        user.getWallet().getBatches().addLast(batch);

        Transaction refundTxn = new Transaction(
                java.util.UUID.randomUUID().toString(),
                user.getUserId(),
                orderId,
                refundAmount,
                TransactionType.REFUND,
                TransactionStatus.COMPLETED,
                currentDay,
                null
        );

        transactionRepository.save(user.getUserId(), refundTxn);
    }

    public void simulateFailedSpend(User user, String orderId, int coinsToSpend, int currentDay) {

        expireCoins(user, currentDay);

        int balance = getBalance(user, currentDay);

        if (balance < coinsToSpend) {

            Transaction txn = new Transaction(
                    java.util.UUID.randomUUID().toString(),
                    user.getUserId(),
                    orderId,
                    coinsToSpend,
                    TransactionType.DEBIT,
                    TransactionStatus.REJECTED,
                    currentDay,
                    null
            );

            transactionRepository.save(user.getUserId(), txn);
            return;
        }

        int remaining = coinsToSpend;
        java.util.List<CoinBatch> deductedBatches = new java.util.ArrayList<>();

        while (remaining > 0) {

            CoinBatch batch = user.getWallet().getBatches().peekFirst();

            if (batch.getCoins() <= remaining) {

                remaining -= batch.getCoins();

                deductedBatches.add(new CoinBatch(batch.getCoins(), batch.getExpiryDay()));

                user.getWallet().getBatches().pollFirst();

            } else {

                deductedBatches.add(new CoinBatch(remaining, batch.getExpiryDay()));

                batch.setCoins(batch.getCoins() - remaining);
                remaining = 0;
            }
        }

        Transaction txn = new Transaction(
                java.util.UUID.randomUUID().toString(),
                user.getUserId(),
                orderId,
                coinsToSpend,
                TransactionType.DEBIT,
                TransactionStatus.IN_PROGRESS,
                currentDay,
                deductedBatches
        );

        transactionRepository.save(user.getUserId(), txn);

        rollbackTransaction(user, txn, currentDay);
    }

    private void rollbackTransaction(User user, Transaction txn, int currentDay) {

        java.util.List<CoinBatch> batches = txn.getAffectedBatches();

        if (batches != null) {
            for (int i = batches.size() - 1; i >= 0; i--) {
                user.getWallet().getBatches().addFirst(batches.get(i));
            }
        }

        txn.setStatus(TransactionStatus.ROLLED_BACK);
    }
}