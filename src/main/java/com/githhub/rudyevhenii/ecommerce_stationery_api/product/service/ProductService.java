package com.githhub.rudyevhenii.ecommerce_stationery_api.product.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.CreateProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.ProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.UpdateProductDto;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    ProductDto createProduct(CreateProductDto dto);

    ProductDto getProductById(UUID id);

    List<ProductDto> getAllProducts();

    ProductDto updateProduct(UUID id, UpdateProductDto dto);

    void deleteProduct(UUID id);

    List<ProductDto> getProductsByCatalogId(UUID catalogId);
}
