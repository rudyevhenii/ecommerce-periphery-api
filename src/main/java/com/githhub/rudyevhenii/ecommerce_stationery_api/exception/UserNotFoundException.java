package com.githhub.rudyevhenii.ecommerce_stationery_api.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
