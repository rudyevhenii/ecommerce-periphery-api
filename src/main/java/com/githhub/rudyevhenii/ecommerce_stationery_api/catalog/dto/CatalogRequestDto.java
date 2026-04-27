package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CatalogRequestDto {
    private String name;
    private String description;
}
