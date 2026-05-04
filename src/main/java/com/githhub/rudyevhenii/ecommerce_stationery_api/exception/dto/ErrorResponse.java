package com.githhub.rudyevhenii.ecommerce_stationery_api.exception.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponse {
    private String message;
    private int statusCode;
    private Instant timestamp;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Map<String, String> errorFields;
}
