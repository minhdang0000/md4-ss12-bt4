package com.example.orderservice.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderCreatedEvent {

    private Long orderId;
    private Long productId;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String customerEmail;
    private LocalDateTime createdAt;
}
