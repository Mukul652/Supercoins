package com.flipkart.SuperCoins.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Transaction {

    private String txnId;
    private String userId;
    private String orderId;
    private int amount;
    private TransactionType type;
    private TransactionStatus status;
    private int day;
    private List<CoinBatch> affectedBatches;
}
