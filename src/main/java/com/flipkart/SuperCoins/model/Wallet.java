package com.flipkart.SuperCoins.model;

import java.util.ArrayDeque;
import java.util.Deque;

public class Wallet {

    private Deque<CoinBatch> batches = new ArrayDeque<>();

    public Deque<CoinBatch> getBatches() {
        return batches;
    }
}
