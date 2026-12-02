package com.kafka.consumer;

import com.constant.KafkaConstants;
import com.event.DeliveryCompletedEventMy;
import com.event.DeliveryCreateEventMy;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryCreateConsumer {
    private final ObjectMapper objectMapper;
    private final DeliveryService deliveryService;

    @KafkaListener(
            topics = KafkaConstants.DELIVERY_CREATE_TOPIC,
            groupId = KafkaConstants.DELIVERY_CREATE_GROUP
    )
    public void consume(
            String message,
            Acknowledgment acknowledgment
    ) throws Exception {

        DeliveryCreateEventMy event =
                objectMapper.readValue(
                        message,
                        DeliveryCreateEventMy.class
                );

        log.info("收到配送建立消息: {}", event.getOrderNo());

        // TODO 调用 OrderService 修改订单状态
        deliveryService.createDelivery(event);

        acknowledgment.acknowledge();
    }
}
