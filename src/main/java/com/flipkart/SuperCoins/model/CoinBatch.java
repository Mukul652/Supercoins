package com.flipkart.SuperCoins.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CoinBatch {

    private int coins;
    private int expiryDay;
}
