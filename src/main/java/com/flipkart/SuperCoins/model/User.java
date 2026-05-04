package com.flipkart.SuperCoins.model;

import lombok.Data;

@Data
public class User {

    private String userId;
    private Tier tier;
    private Wallet wallet;
    private int lifetimeEarnedCoins;

    public User(String userId, Tier tier) {
        this.userId = userId;
        this.tier = tier;
        this.wallet = new Wallet();
        this.lifetimeEarnedCoins = 0;
    }
}
