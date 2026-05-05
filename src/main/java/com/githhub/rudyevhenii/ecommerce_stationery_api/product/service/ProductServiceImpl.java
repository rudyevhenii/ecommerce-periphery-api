package com.githhub.rudyevhenii.ecommerce_stationery_api.product.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.repository.CatalogRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceAlreadyExistsException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.repository.ProductRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.CreateProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.ProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.UpdateProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CatalogRepository catalogRepository;

    @Override
    @Transactional
    public ProductDto createProduct(CreateProductDto dto) {
        UUID id = dto.catalogId();
        CatalogEntity catalogEntity = catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog does not exist with id: %s"
                        .formatted(id)));

        if (productRepository.existsByName(dto.name())) {
            throw new ResourceAlreadyExistsException("Product already exists with name: %s".formatted(dto.name()));
        }

        ProductEntity productEntity = productMapper.toEntity(dto);
        catalogEntity.addProduct(productEntity);

        return productMapper.toDto(productRepository.save(productEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductById(UUID id) {
        ProductEntity productEntity = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product does not exist with id: %s"
                        .formatted(id)));

        return productMapper.toDto(productEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ProductDto updateProduct(UUID id, UpdateProductDto dto) {
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        productMapper.toUpdateEntity(dto, entity);
        ProductEntity saved = productRepository.save(entity);

        return productMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getProductsByCatalogId(UUID catalogId) {
        return productRepository.findByCatalogId(catalogId).stream()
                .map(productMapper::toDto)
                .toList();
    }
}