package com.flipkart.SuperCoins.driver;

import com.flipkart.SuperCoins.model.*;
import com.flipkart.SuperCoins.repository.*;
import com.flipkart.SuperCoins.service.*;

import java.util.Arrays;

public class Driver {

    public static void main(String[] args) {

        UserRepository userRepository = new UserRepository();
        TransactionRepository transactionRepository = new TransactionRepository();

        AuthService authService = new AuthService(userRepository);
        WalletService walletService = new WalletService(transactionRepository);

        authService.preloadUsers(Arrays.asList(
                new User("u1", Tier.REGULAR),
                new User("u2", Tier.PLUS)
        ));

        int currentDay;

        currentDay = 1;
        authService.login("u1");
        walletService.earnCoins(authService.getCurrentUser(), "O-101", 3000, currentDay);
        // Roll Back Logic Testing Code
//        currentDay = 2;
//        walletService.simulateFailedSpend(
//                authService.getCurrentUser(),
//                "O-ROLLBACK",
//                20,
//                currentDay
//        );
//
//        System.out.println("Balance after rollback: " +
//                walletService.getBalance(authService.getCurrentUser(), currentDay));
//        for (Transaction txn : transactionRepository.findByUser("u1")) {
//            System.out.println(
//                    "[Day " + txn.getDay() + "] " +
//                            txn.getType() + " " +
//                            txn.getAmount() + " (" + txn.getOrderId() + ") - " +
//                            txn.getStatus()
//            );
//        }

        currentDay = 10;
        walletService.earnCoins(authService.getCurrentUser(), "O-102", 5000, currentDay);

        currentDay = 15;
        walletService.spendCoins(authService.getCurrentUser(), "O-103", 30, currentDay);

        currentDay = 35;
        System.out.println("Balance: " + walletService.getBalance(authService.getCurrentUser(), currentDay));

        try {
            walletService.spendCoins(authService.getCurrentUser(), "O-104", 100, currentDay);
        } catch (Exception e) {
//            System.out.println("Spend failed");
        }

        walletService.spendCoins(authService.getCurrentUser(), "O-105", 40, currentDay);

        currentDay = 36;
        walletService.cancelOrder(authService.getCurrentUser(), "O-105", currentDay);

        for (Transaction txn : transactionRepository.findByUser("u1")) {

            String orderPart = txn.getOrderId() != null ? " (" + txn.getOrderId() + ")" : "";

            System.out.println(
                    "[Day " + txn.getDay() + "] " +
                            txn.getType() + " " +
                            txn.getAmount() +
                            orderPart +
                            " - " +
                            txn.getStatus()
            );
        }

        authService.logout();

        authService.login("u2");
        walletService.earnCoins(authService.getCurrentUser(), "O-201", 2000, 1);

        System.out.println("Balance u2: " +
                walletService.getBalance(authService.getCurrentUser(), 1));
    }
}