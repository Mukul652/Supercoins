package com.flipkart.SuperCoins.repository;

import com.flipkart.SuperCoins.model.Transaction;

import java.util.*;

public class TransactionRepository {

    private final Map<String, List<Transaction>> store = new HashMap<>();

    public void save(String userId, Transaction txn) {
        store.computeIfAbsent(userId, k -> new ArrayList<>()).add(txn);
    }

    public List<Transaction> findByUser(String userId) {
        return store.getOrDefault(userId, new ArrayList<>());
    }
}