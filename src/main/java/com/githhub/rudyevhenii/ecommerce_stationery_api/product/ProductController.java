package com.githhub.rudyevhenii.ecommerce_stationery_api.product;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.CreateProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.ProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.UpdateProductDto;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController implements ProductApi {

    private final ProductService productService;

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable UUID id) {
        ProductDto response = productService.getProductById(id);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        List<ProductDto> response = productService.getAllProducts();
        return ResponseEntity.ok(response);
    }

    @Override
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody CreateProductDto dto) {
        ProductDto response = productService.createProduct(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable UUID id,
            @Valid @RequestBody UpdateProductDto dto) {
        ProductDto response = productService.updateProduct(id, dto);
        return ResponseEntity.ok(response);
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent()
                .build();
    }

    @Override
    @GetMapping("/catalog/{catalogId}")
    public ResponseEntity<List<ProductDto>> getProductsByCatalogId(@PathVariable UUID catalogId) {
        List<ProductDto> response = productService.getProductsByCatalogId(catalogId);
        return ResponseEntity.ok(response);
    }
}
