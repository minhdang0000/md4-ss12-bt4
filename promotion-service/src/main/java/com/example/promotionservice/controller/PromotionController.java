package com.example.promotionservice.controller;

import com.example.promotionservice.dto.PromotionNotifyRequest;
import com.example.promotionservice.service.PromotionPublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionPublisherService promotionPublisherService;

    @PostMapping("/notify")
    public ResponseEntity<String> notifyUpdate(@Valid @RequestBody PromotionNotifyRequest request) {
        promotionPublisherService.publishPromotionUpdate(request.getProductId());
        return ResponseEntity.ok("Đã gửi thông báo cập nhật khuyến mãi cho productId=" + request.getProductId());
    }
}
