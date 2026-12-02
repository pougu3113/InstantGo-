package com.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RedisUtil {

    private static final RedisScript<Long> DEDUCT_STOCK_SCRIPT =
            RedisScript.of(new ClassPathResource("lua/deduct-stock.lua"), Long.class);

    private static final RedisScript<Long> ADD_STOCK_SCRIPT =
            RedisScript.of(new ClassPathResource("lua/add-stock.lua"), Long.class);

    private final StringRedisTemplate redisTemplate;

    public RedisUtil(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Long deductStock(String key, int quantity) {
        return redisTemplate.execute(DEDUCT_STOCK_SCRIPT, List.of(key), Integer.toString(quantity));
    }

    public Long addStock(String key, int quantity) {
        return redisTemplate.execute(ADD_STOCK_SCRIPT, List.of(key), Integer.toString(quantity));
    }
}
