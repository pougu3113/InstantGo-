package com.Service.Impl;

import com.mapper.OutboxEventMapper;
import com.pojo.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {

    private final OutboxEventMapper outboxEventMapper;

    @Value("${instantgo.outbox.batch-size:10}")
    private int batchSize;

    @Value("${instantgo.outbox.lease-seconds:180}")
    private int leaseSeconds;

    @Transactional(rollbackFor = Exception.class)
    public List<OutboxEvent> claimBatch() {

        // 1. 查询并锁定待领取消息
        List<OutboxEvent> events =
                outboxEventMapper.selectClaimable(batchSize);

        List<OutboxEvent> claimed = new ArrayList<>();

        // 2. CAS 领取
        for (OutboxEvent event : events) {

            int rows = outboxEventMapper.claim(
                    event.getEventId(),
                    event.getVersion(),
                    leaseSeconds
            );

            if (rows == 1) {

                // 更新内存中的版本
                event.setVersion(event.getVersion() + 1);

                event.setStatus("SENDING");

                claimed.add(event);
            }
        }

        return claimed;
    }
}