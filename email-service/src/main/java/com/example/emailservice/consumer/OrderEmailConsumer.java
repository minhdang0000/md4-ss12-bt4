package com.example.emailservice.consumer;

import com.example.emailservice.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderEmailConsumer {

    @KafkaListener(
            topics = "${app.kafka.topic.order-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info(
                "[email-group] Gửi email xác nhận đơn hàng orderId={} tới {}",
                event.getOrderId(),
                event.getCustomerEmail()
        );
    }
}
