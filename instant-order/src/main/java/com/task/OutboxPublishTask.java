package com.task;

import com.Service.Impl.OutboxClaimService;
import com.Service.Impl.OutboxStateService;
import com.kafka.producer.KafkaProducerService;
import com.pojo.entity.OutboxEvent;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublishTask {

    private final OutboxClaimService claimService;

    private final KafkaProducerService producerService;

    private final OutboxStateService stateService;

    /**
     * 定时扫描并投递 Outbox
     */
    @Scheduled(
            fixedDelayString =
                    "${instantgo.outbox.fixed-delay-ms:1000}"
    )
    public void publishBatch() {

        // 1. 批量领取消息
        List<OutboxEvent> events = claimService.claimBatch();

        if (events == null || events.isEmpty()) {
            return;
        }

        log.info("本轮领取 Outbox 消息数量：{}", events.size());

        // 2. 逐条异步发送
        for (OutboxEvent event : events) {

            try {

                producerService.GeneralSend(event)
                        .whenCompleteAsync((result, exception) -> {

                            if (exception == null) {

                                // 3. Kafka 发送成功
                                stateService.markSent(
                                        event.getEventId(),
                                        event.getVersion()
                                );

                                log.info(
                                        "Outbox 投递成功，eventId={}，orderNo={}",
                                        event.getEventId(),
                                        event.getOrderNo()
                                );

                            } else {

                                // 4. Kafka 发送失败
                                stateService.markFailed(
                                        event.getEventId(),
                                        event.getVersion(),
                                        event.getRetryCount()
                                );

                                log.error(
                                        "Outbox 投递失败，eventId={}",
                                        event.getEventId(),
                                        exception
                                );
                            }
                        });

            } catch (Exception e) {

                // 处理 GeneralSend 在返回 Future 之前发生的异常
                stateService.markFailed(
                        event.getEventId(),
                        event.getVersion(),
                        event.getRetryCount()
                );

                log.error(
                        "Outbox 消息构建失败，eventId={}",
                        event.getEventId(),
                        e
                );
            }
        }
    }
}