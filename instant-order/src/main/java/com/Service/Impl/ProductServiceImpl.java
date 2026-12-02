package com.Service.Impl;

import com.Service.ProductService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.constant.RedisConstants;
import com.enums.OutboxEventType;
import com.event.MerchantAddProductEventMy;
import com.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapper.MerchantStockConsumptionMapper;
import com.mapper.ProductMapper;
import com.pojo.entity.OutboxEvent;
import com.pojo.entity.Product;
import com.pojo.vo.OrderCreateVO;
import com.pojo.vo.ProductInfoVO;
import com.result.Result;
import com.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final StringRedisTemplate redisTemplate;
    private final ProductMapper productMapper;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;
    private final MerchantStockConsumptionMapper stockConsumptionMapper;
    private final StockCacheService stockCacheService;

    @Override
    public Result getInfo(long id) throws JsonProcessingException {

        //当前所取商品信息在Redis的缓存
        String redis_key = RedisConstants.PRODUCT_INFO_PREFIX + id;

        //获得缓存
        String s = redisTemplate.opsForValue().get(redis_key);

        //商品info
        ProductInfoVO productInfo = new ProductInfoVO();

        //判断是否为null:重新构建缓存
        if (s == null){
            String lock_key = RedisConstants.PRODUCT_LOCK_PREFIX + id;
            RLock lock = redissonClient.getLock(lock_key);

            lock.lock();

            //查询商品库存
            LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.select(
                            Product::getId,
                            Product::getName,
                            Product::getDescription,
                            Product::getMerchantId,
                            Product::getPrice
                    )
                    .eq(Product::getId, id);
            Product product = productMapper.selectOne(queryWrapper);

            //为null,插入空值
            if (product == null){
                redisTemplate.opsForValue().set(redis_key, "");
                lock.unlock();
                return Result.fail(ErrorCode.NOT_FOUND, "不存在该商品");
            }

            BeanUtils.copyProperties(product, productInfo);

            //建立缓存
            s = objectMapper.writeValueAsString(productInfo);

            redisTemplate.opsForValue().set(redis_key, s);

            lock.unlock();
        }


        //判断是否为空值:数据库不存在该商品,解决缓存穿透问题
        if (s.isEmpty()){
            return Result.fail(ErrorCode.NOT_FOUND, "不存在该商品");
        }

        productInfo = objectMapper.readValue(s, ProductInfoVO.class);

        return Result.success(objectMapper.writeValueAsString(productInfo));
    }

    @Override
    @Transactional
    public void addAvailable(MerchantAddProductEventMy event, String consumptionKey) {
        if (event.getProductId() == null || event.getQuantity() <= 0) {
            throw new IllegalArgumentException("补货事件必须包含商品 ID 和正数库存");
        }

        try {
            stockConsumptionMapper.record(consumptionKey);
        } catch (DuplicateKeyException ignored) {
            return;
        }

        long productId = event.getProductId();
        LambdaUpdateWrapper<Product> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Product::getId, productId)
                .setSql("available_stock = available_stock + {0}", event.getQuantity());

        if (productMapper.update(updateWrapper) != 1) {
            throw new IllegalStateException("商品补货失败，productId=" + productId);
        }

        stockCacheService.increaseAfterCommit(productId, event.getQuantity());
    }
}
