package com.example.productservice.controller;

import com.example.productservice.model.dto.PurchaseRequest;
import com.example.productservice.model.dto.PurchaseResponse;
import com.example.productservice.service.ProductPurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductPurchaseController {

    private final ProductPurchaseService productPurchaseService;

    @PostMapping("/{id}/purchase")
    public ResponseEntity<PurchaseResponse> purchase(
            @PathVariable("id") Long id,
            @Valid @RequestBody PurchaseRequest request
    ) {
        PurchaseResponse response = productPurchaseService.purchaseProduct(id, request.getQuantity());
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
}
