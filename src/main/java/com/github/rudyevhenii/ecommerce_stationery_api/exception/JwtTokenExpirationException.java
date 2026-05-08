package com.github.rudyevhenii.ecommerce_stationery_api.exception;

public class JwtTokenExpirationException extends RuntimeException {
    public JwtTokenExpirationException(String message) {
        super(message);
    }
}
