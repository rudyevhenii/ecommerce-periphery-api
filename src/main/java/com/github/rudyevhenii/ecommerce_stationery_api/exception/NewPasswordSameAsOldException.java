package com.github.rudyevhenii.ecommerce_stationery_api.exception;

public class NewPasswordSameAsOldException extends RuntimeException {
    public NewPasswordSameAsOldException(String message) {
        super(message);
    }
}
