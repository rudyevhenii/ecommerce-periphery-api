package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.ChangePromotionStatusRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.CreatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.PromotionResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.UpdatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.service.PromotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
public class PromotionController implements PromotionApi {

    private final PromotionService promotionService;

    @Override
    @PostMapping
    public ResponseEntity<PromotionResponseDto> createPromotion(@RequestBody CreatePromotionRequestDto dto) {
        PromotionResponseDto response = promotionService.createPromotion(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<PromotionResponseDto> getPromotionById(@PathVariable UUID id) {
        PromotionResponseDto response = promotionService.getPromotionById(id);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping
    public ResponseEntity<List<PromotionResponseDto>> getAllPromotions() {
        List<PromotionResponseDto> response = promotionService.getAllPromotions();
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/active")
    public ResponseEntity<List<PromotionResponseDto>> getActivePromotions() {
        List<PromotionResponseDto> response = promotionService.getActivePromotions();
        return ResponseEntity.ok(response);
    }

    @Override
    @PatchMapping("/{id}")
    public ResponseEntity<PromotionResponseDto> updatePromotion(@PathVariable UUID id,
                                                                @RequestBody UpdatePromotionRequestDto dto) {
        PromotionResponseDto response = promotionService.updatePromotion(id, dto);
        return ResponseEntity.ok(response);
    }

    @Override
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changePromotionStatus(@PathVariable UUID id,
                                                      @RequestBody ChangePromotionStatusRequestDto dto) {
        promotionService.changePromotionStatus(id, dto);
        return ResponseEntity.noContent()
                .build();
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePromotion(@PathVariable UUID id) {
        promotionService.deletePromotion(id);
        return ResponseEntity.noContent()
                .build();
    }
}
