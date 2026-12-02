package com.service.Impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.constant.RedisConstants;
import com.enums.DeliveryStatus;
import com.enums.OutboxEventType;
import com.enums.OutboxStatus;
import com.event.DeliveryCreateEventMy;
import com.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mapper.DeliveryTaskMapper;
import com.mapper.OutboxEventMapper;
import com.pojo.entity.DeliveryTask;
import com.pojo.entity.OutboxEvent;
import com.result.Result;
import com.service.DeliveryService;
import com.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryServiceImpl implements DeliveryService {
    private final DeliveryTaskMapper deliveryTaskMapper;
    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final OutboxEventMapper outboxEventMapper;

    @Override
    @Transactional
    public void createDelivery(DeliveryCreateEventMy event) {
        String orderNo = event.getOrderNo();
        long userId = event.getUserId();

        DeliveryTask deliveryTask = new DeliveryTask();

        deliveryTask.setOrderNo(orderNo);
        deliveryTask.setUserId(userId);
        deliveryTask.setStatus(DeliveryStatus.WAITING.getCode());

        int insert = deliveryTaskMapper.insert(deliveryTask);

        if (insert == 0){
            log.info("插入失败{}", orderNo);
            return;
        }

        String redis_key = RedisConstants.DELIVERY_ORDER_PREFIX + orderNo;

        redisTemplate.opsForValue().set(redis_key, String.valueOf(userId));

        log.info("插入成功{}", orderNo);
    }

    @Override
    public Result getOrder(String orderNo) throws JsonProcessingException {
        Long riderId = JwtUtil.getCurrentUserId();
        String cacheKey = RedisConstants.DELIVERY_ORDER_PREFIX + orderNo;
        RLock lock = redissonClient.getLock(RedisConstants.DELIVERY_GET_LOCK_PREFIX + orderNo);
        lock.lock();
        try {
            String cachedUserId = redisTemplate.opsForValue().get(cacheKey);
            if ("".equals(cachedUserId)) {
                return Result.fail(ErrorCode.NOT_FOUND, "不存在该配送订单或已被别人抢到");
            }
            if (cachedUserId == null && deliveryTaskMapper.selectById(orderNo) == null) {
                return Result.fail(ErrorCode.NOT_FOUND, "不存在该配送订单");
            }

            LambdaUpdateWrapper<DeliveryTask> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(DeliveryTask::getRiderId, riderId)
                    .set(DeliveryTask::getStatus, DeliveryStatus.DELIVERING.getCode())
                    .eq(DeliveryTask::getOrderNo, orderNo)
                    .eq(DeliveryTask::getStatus, DeliveryStatus.WAITING.getCode())
                    .isNull(DeliveryTask::getRiderId);

            if (deliveryTaskMapper.update(updateWrapper) == 0) {
                return Result.fail(ErrorCode.ORDER_STATUS_ERROR, "该配送订单已不可抢");
            }
            try {
                redisTemplate.opsForValue().set(cacheKey, "");
            } catch (RuntimeException exception) {
                log.error("抢单已写入数据库，更新配送缓存失败，orderNo={}", orderNo, exception);
            }
            return Result.success("成功抢到订单");
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional
    public Result confirmOrder(String orderNo) {
        Long riderId = JwtUtil.getCurrentUserId();
        DeliveryTask deliveryTask = deliveryTaskMapper.selectById(orderNo);
        if (deliveryTask == null) {
            return Result.fail(ErrorCode.NOT_FOUND, "不存在该配送订单");
        }
        if (!Objects.equals(deliveryTask.getRiderId(), riderId)) {
            return Result.fail(ErrorCode.FORBIDDEN, "你不是该订单骑手");
        }
        if (!DeliveryStatus.DELIVERING.getCode().equals(deliveryTask.getStatus())) {
            return Result.fail(ErrorCode.ORDER_STATUS_ERROR, "该订单当前不能确认送达");
        }

        LambdaUpdateWrapper<DeliveryTask> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(DeliveryTask::getStatus, DeliveryStatus.DELIVERED.getCode())
                .eq(DeliveryTask::getOrderNo, orderNo)
                .eq(DeliveryTask::getRiderId, riderId)
                .eq(DeliveryTask::getStatus, DeliveryStatus.DELIVERING.getCode());
        if (deliveryTaskMapper.update(updateWrapper) != 1) {
            return Result.fail(ErrorCode.ORDER_STATUS_ERROR, "配送状态已变化");
        }

        OutboxEvent event = new OutboxEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setOrderNo(orderNo);
        event.setUserId(riderId);
        event.setEventType(OutboxEventType.DELIVERY_COMPLETED.getCode());
        event.setStatus(OutboxStatus.PENDING.name());
        if (outboxEventMapper.insert(event) != 1) {
            throw new IllegalStateException("写入配送完成事件失败，orderNo=" + orderNo);
        }
        return Result.success();
    }
}
