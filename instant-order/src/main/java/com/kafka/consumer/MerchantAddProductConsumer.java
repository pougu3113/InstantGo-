package com.kafka.consumer;

import com.Service.ProductService;
import com.constant.KafkaConstants;
import com.event.MerchantAddProductEventMy;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class MerchantAddProductConsumer {

    private final ObjectMapper objectMapper;
    private final ProductService productService;

    @KafkaListener(
            topics = KafkaConstants.MERCHANT_ADD_PRODUCT_TOPIC,
            groupId = KafkaConstants.MERCHANT_ADD_PRODUCT_GROUP
    )
    public void consume(
            ConsumerRecord<String, String> record,
            Acknowledgment acknowledgment
    ) throws Exception {

        MerchantAddProductEventMy event =
                objectMapper.readValue(
                        record.value(),
                        MerchantAddProductEventMy.class
                );

        log.info("收到商品新增消息: {}", event.getProductId());

        Header eventId = record.headers().lastHeader(KafkaConstants.OUTBOX_EVENT_ID_HEADER);
        String consumptionKey = eventId == null || eventId.value() == null || eventId.value().length == 0
                ? "record:" + record.topic() + ":" + record.partition() + ":" + record.offset()
                : "event:" + new String(eventId.value(), StandardCharsets.UTF_8);
        productService.addAvailable(event, consumptionKey);

        acknowledgment.acknowledge();
    }
}
