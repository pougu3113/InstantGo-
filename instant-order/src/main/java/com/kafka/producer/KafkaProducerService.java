package com.kafka.producer;

import cn.hutool.core.bean.BeanUtil;
import com.constant.KafkaConstants;
import com.enums.OutboxEventType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.pojo.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public CompletableFuture<SendResult<String, String>> GeneralSend(
            OutboxEvent sending_event
    ){
        String message;
        OutboxEventType type = OutboxEventType.fromCode(sending_event.getEventType());
        Object messageEvent = BeanUtil.copyProperties(sending_event, type.getEvent());


        try {
            message = objectMapper.writeValueAsString(messageEvent);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Kafka 消息序列化失败", e);
        }

        String key = type == OutboxEventType.MERCHANT_ADD_PRODUCT
                ? String.valueOf(sending_event.getProductId())
                : sending_event.getOrderNo();
        ProducerRecord<String, String> record = new ProducerRecord<>(type.getTopic(), key, message);
        record.headers().add(KafkaConstants.OUTBOX_EVENT_ID_HEADER,
                sending_event.getEventId().getBytes(StandardCharsets.UTF_8));
        return kafkaTemplate.send(record);
    }

}
