package com.githhub.rudyevhenii.ecommerce_stationery_api.common;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class GeneratorUtils {

    public Instant now() {
        return Instant.now();
    }

    public UUID uuid() {
        return UUID.randomUUID();
    }

}
