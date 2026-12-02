package com.kafka.consumer;

import com.Service.OrderService;
import com.constant.KafkaConstants;
import com.event.DeliveryCompletedEventMy;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryCompletedConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(
            topics = KafkaConstants.DELIVERY_COMPLETED_TOPIC,
            groupId = KafkaConstants.DELIVERY_COMPLETED_GROUP
    )
    public void consume(
            String message,
            Acknowledgment acknowledgment
    ) throws Exception {

        DeliveryCompletedEventMy event =
                objectMapper.readValue(
                        message,
                        DeliveryCompletedEventMy.class
                );

        log.info("收到配送完成消息: {}", event.getOrderNo());

        // TODO 调用 OrderService 修改订单状态
        orderService.Completed(event);

        acknowledgment.acknowledge();
    }
}
