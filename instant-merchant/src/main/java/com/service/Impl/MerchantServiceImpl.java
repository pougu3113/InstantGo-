package com.service.Impl;

import com.client.OrderClient;
import com.enums.OutboxEventType;
import com.exception.ErrorCode;
import com.mapper.OutboxEventMapper;
import com.pojo.entity.Order;
import com.pojo.entity.OutboxEvent;
import com.result.Result;
import com.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {
    private final OutboxEventMapper outboxEventMapper;

    private final OrderClient orderClient;

    @Override
    @Transactional
    public Result addAvailable(long productId, int addQuantity) {
        // 写入补货事件。使用独立事件编号避免共用占位订单号。
        OutboxEvent event = new OutboxEvent();
        // 生成事件唯一 ID,用于消息幂等
        String eventId = UUID.randomUUID().toString();
        event.setEventId(eventId);
        event.setProductId(productId);
        event.setOrderNo(eventId);
        event.setQuantity(addQuantity);
        event.setEventType(OutboxEventType.MERCHANT_ADD_PRODUCT.getCode());
        int rows = outboxEventMapper.insert(event);

        if (rows == 0){
            return Result.fail(ErrorCode.SYSTEM_ERROR, "新增数量失败!");
        }

        return Result.success();
    }

    @Override
    public Result confirmOrder(Order order) {
        if (orderClient.confirmOrder(order.getOrderNo()) == 0) {
            return Result.fail(ErrorCode.ORDER_STATUS_ERROR, "订单状态已变化或无权确认");
        }

        return Result.success();
    }
}
