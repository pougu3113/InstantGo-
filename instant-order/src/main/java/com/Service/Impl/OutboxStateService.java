package com.Service.Impl;

import com.mapper.OutboxEventMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxStateService {

    private final OutboxEventMapper outboxEventMapper;

    @Value("${instantgo.outbox.max-retries:5}")
    private int maxRetries;

    /**
     * 消息投递成功
     */
    @Transactional(rollbackFor = Exception.class)
    public void markSent(String eventId, Long version) {

        int rows = outboxEventMapper.markSent(
                eventId,
                version
        );

        if (rows == 0) {
            log.warn(
                    "Outbox成功状态更新失败，eventId={}, version={}",
                    eventId,
                    version
            );
        }
    }

    /**
     * 消息投递失败
     */
    @Transactional(rollbackFor = Exception.class)
    public void markFailed(
            String eventId,
            Long version,
            Integer retryCount
    ) {

        int count = retryCount == null ? 0 : retryCount;

        // 指数退避：5、10、20、40、80秒
        int delaySeconds = Math.min(
                5 * (1 << Math.min(count, 4)),
                300
        );

        int rows = outboxEventMapper.markFailed(
                eventId,
                version,
                maxRetries,
                delaySeconds
        );

        if (rows == 0) {
            log.warn(
                    "Outbox失败状态更新未生效，eventId={}, version={}",
                    eventId,
                    version
            );
        }
    }
}