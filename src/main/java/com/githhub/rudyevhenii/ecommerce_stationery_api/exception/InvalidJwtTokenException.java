package com.githhub.rudyevhenii.ecommerce_stationery_api.exception;

public class InvalidJwtTokenException extends RuntimeException {
    public InvalidJwtTokenException(String message) {
        super(message);
    }
}
