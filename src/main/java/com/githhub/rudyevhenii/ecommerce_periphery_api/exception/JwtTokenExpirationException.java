package com.githhub.rudyevhenii.ecommerce_periphery_api.exception;

public class JwtTokenExpirationException extends RuntimeException   {
    public JwtTokenExpirationException(String message) {
        super(message);
    }
}
