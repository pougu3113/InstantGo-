package com.config;

import com.constant.KafkaConstants;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@RequiredArgsConstructor
public class KafkaTopicConfig {

    @Bean
    public NewTopic merchantAddProductTopic() {
        return TopicBuilder
                .name(KafkaConstants.MERCHANT_ADD_PRODUCT_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic userOrderCreateTopic() {
        return TopicBuilder
                .name(KafkaConstants.USER_ORDER_CREATE_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic deliveryCreateTopic() {
        return TopicBuilder
                .name(KafkaConstants.DELIVERY_CREATE_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate) {

        // 指定死信队列
        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) ->
                                new TopicPartition(
                                        record.topic() + ".DLT",
                                        -1
                                )
                );

        // 5秒间隔，重试5次
        FixedBackOff backOff = new FixedBackOff(5000L, 5L);

        return new DefaultErrorHandler(
                recoverer,
                backOff
        );
    }
}