package com.example.promotionservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PromotionPublisherService {

    private final StringRedisTemplate stringRedisTemplate;
    private final String promotionChannel;

    public PromotionPublisherService(
            StringRedisTemplate stringRedisTemplate,
            @Value("${app.redis.channel.promotion-updates}") String promotionChannel
    ) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.promotionChannel = promotionChannel;
    }

    public void publishPromotionUpdate(Long productId) {
        String payload = String.valueOf(productId);
        stringRedisTemplate.convertAndSend(promotionChannel, payload);
        log.info("Published promotion update to channel={} with productId={}", promotionChannel, payload);
    }
}
