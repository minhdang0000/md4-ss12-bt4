package com.example.productservice.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionUpdateListener {

    private final CacheManager cacheManager;

    public void onMessage(String message) {
        if (message == null) {
            return;
        }
        String trimmed = message.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        Long productId;
        try {
            productId = Long.valueOf(trimmed);
        } catch (NumberFormatException ex) {
            log.warn("Bỏ qua message không hợp lệ từ promotion-updates: {}", message);
            return;
        }

        Cache productCache = cacheManager.getCache("products");
        if (productCache != null) {
            productCache.evict(productId);
            log.info("Đã xóa cache Redis products::{} theo sự kiện promotion-updates", productId);
        }
    }
}
