package com.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.constant.RedisConstants;
import com.mapper.ProductMapper;
import com.pojo.entity.Product;
import com.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockCacheService {

    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final ProductMapper productMapper;
    private final RedisUtil redisUtil;

    public String getOrLoad(long productId) {
        String key = RedisConstants.PRODUCT_AVAILABLE_PREFIX + productId;
        String stock = redisTemplate.opsForValue().get(key);
        if (stock != null) {
            return stock;
        }

        RLock lock = redissonClient.getLock(RedisConstants.STOCK_LOCK_PREFIX + productId);
        lock.lock();
        try {
            stock = redisTemplate.opsForValue().get(key);
            if (stock == null) {
                Product product = productMapper.selectOne(new LambdaQueryWrapper<Product>()
                        .select(Product::getAvailableStock)
                        .eq(Product::getId, productId));
                stock = product == null ? "" : product.getAvailableStock().toString();
                redisTemplate.opsForValue().set(key, stock);
            }
            return stock;
        } finally {
            lock.unlock();
        }
    }

    public void increaseAfterCommit(long productId, int quantity) {
        RLock lock = redissonClient.getLock(RedisConstants.STOCK_LOCK_PREFIX + productId);
        lock.lock();
        try {
            // 用同一把锁协调缓存重建，避免对已经包含本次加量的缓存重复加库存。
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    try {
                        if (status == STATUS_COMMITTED) {
                            redisUtil.addStock(RedisConstants.PRODUCT_AVAILABLE_PREFIX + productId, quantity);
                        }
                    } catch (RuntimeException exception) {
                        log.error("MySQL 已提交，Redis 库存更新失败，productId={}", productId, exception);
                    } finally {
                        lock.unlock();
                    }
                }
            });
        } catch (RuntimeException exception) {
            lock.unlock();
            throw exception;
        }
    }
}
