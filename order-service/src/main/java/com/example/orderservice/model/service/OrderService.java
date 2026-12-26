package com.example.orderservice.model.service;

import com.example.orderservice.model.dto.CreateOrderRequest;
import com.example.orderservice.model.dto.OrderCreatedEvent;
import com.example.orderservice.model.dto.OrderResponse;
import com.example.orderservice.model.entity.Order;
import com.example.orderservice.model.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final String orderEventsTopic;


    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        BigDecimal totalPrice = request.getUnitPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setCustomerEmail(request.getCustomerEmail());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(savedOrder.getId());
        event.setProductId(savedOrder.getProductId());
        event.setQuantity(savedOrder.getQuantity());
        event.setTotalPrice(savedOrder.getTotalPrice());
        event.setCustomerEmail(savedOrder.getCustomerEmail());
        event.setCreatedAt(savedOrder.getCreatedAt());

        String key = String.valueOf(savedOrder.getId());
        kafkaTemplate.send(orderEventsTopic, key, event);
        log.info("Published OrderCreatedEvent to topic {} with key={}", orderEventsTopic, key);

        return OrderResponse.from(savedOrder);
    }
}