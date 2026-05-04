package com.flipkart.SuperCoins.exception;

public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}