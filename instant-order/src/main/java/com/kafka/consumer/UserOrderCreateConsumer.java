package com.kafka.consumer;

import com.Service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.constant.KafkaConstants;
import com.enums.OrderStatus;
import com.event.UserOrderCreateEventMy;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.mapper.OrderMapper;
import com.pojo.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserOrderCreateConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;
    private final OrderMapper orderMapper;


    @KafkaListener(
            topics = KafkaConstants.USER_ORDER_CREATE_TOPIC,
            groupId = KafkaConstants.USER_ORDER_CREATE_GROUP
    )
    public void consume(
            String message,
            Acknowledgment acknowledgment
    ) throws Exception {


        UserOrderCreateEventMy event =
                objectMapper.readValue(
                        message,
                        UserOrderCreateEventMy.class
                );

        //实现消费幂等
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getOrderNo, event.getOrderNo());

        log.info("收到下单消息: {}", event.getOrderNo());

        Order order = orderMapper.selectOne(queryWrapper);
        if (order != null){
            log.info("order-create消费者:该订单已创建过");
            return;
        }


        // TODO 调用 OrderService
        orderService.ProcessOrder(event);

        // 业务处理成功后才确认
        acknowledgment.acknowledge();
    }
}
