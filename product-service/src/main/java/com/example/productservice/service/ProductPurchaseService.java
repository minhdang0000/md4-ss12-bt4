package com.example.productservice.service;

import java.util.concurrent.TimeUnit;

import com.example.productservice.model.dto.PurchaseResponse;
import com.example.productservice.model.entity.Product;
import com.example.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductPurchaseService {

    private final ProductRepository productRepository;
    private final RedissonClient redissonClient;
    private final TransactionTemplate transactionTemplate;
    private final CacheManager cacheManager;

    public PurchaseResponse purchaseProduct(Long productId, Integer quantity) {
        String lockKey = "lock:product:" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        boolean isLocked = false;

        try {
            isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                return new PurchaseResponse(false, "Hệ thống đang bận, vui lòng thử lại sau", null);
            }

            PurchaseResponse result = transactionTemplate.execute(status -> {
                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm: " + productId));

                if (product.getStock() < quantity) {
                    return new PurchaseResponse(false, "Sản phẩm đã hết hàng", product.getStock());
                }

                int newStock = product.getStock() - quantity;
                product.setStock(newStock);
                productRepository.save(product);

                Cache productCache = cacheManager.getCache("products");
                if (productCache != null) {
                    productCache.evict(productId);
                }

                log.info("Mua thành công productId={}, số lượng={}, tồn còn lại={}", productId, quantity, newStock);
                return new PurchaseResponse(true, "Đặt mua thành công", newStock);
            });

            if (result == null) {
                return new PurchaseResponse(false, "Không thể xử lý đơn hàng", null);
            }
            return result;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new PurchaseResponse(false, "Quá trình xử lý bị gián đoạn", null);
        } finally {
            if (isLocked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
