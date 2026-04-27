package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CatalogResponseDto {
    private UUID id;
    private String name;
    private String description;
}
