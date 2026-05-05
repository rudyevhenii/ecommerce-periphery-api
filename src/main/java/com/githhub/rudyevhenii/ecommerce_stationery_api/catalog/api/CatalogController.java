package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.service.CatalogService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/catalogs")
@RequiredArgsConstructor
public class CatalogController implements CatalogApi {

    private final CatalogService catalogService;

    @GetMapping
    public ResponseEntity<List<CatalogResponseDto>> getAllCatalogs() {
        List<CatalogResponseDto> response = catalogService.findAllCatalogs();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CatalogResponseDto> getCatalogById(@PathVariable UUID id) {
        CatalogResponseDto response = catalogService.findCatalogById(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CatalogResponseDto> createCatalog(@Valid @RequestBody CatalogRequestDto request) {
        CatalogResponseDto response = catalogService.createCatalog(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CatalogResponseDto> updateCatalog(@PathVariable UUID id,
                                                            @Valid @RequestBody CatalogRequestDto request) {
        CatalogResponseDto response = catalogService.updateCatalog(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCatalog(@PathVariable UUID id) {
        catalogService.deleteCatalog(id);
        return ResponseEntity.noContent()
                .build();
    }

}