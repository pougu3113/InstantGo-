package com.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pojo.entity.OutboxEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OutboxEventMapper extends BaseMapper<OutboxEvent> {

    /**
     * 查询可领取的消息并锁定
     */
    @Select("""
        SELECT *
        FROM outbox_event
        WHERE (
            (status = 'PENDING'
             AND next_retry_at <= UTC_TIMESTAMP(3))
            OR
            (status = 'SENDING'
             AND lease_until <= UTC_TIMESTAMP(3))
        )
        ORDER BY next_retry_at ASC
        LIMIT #{limit}
        FOR UPDATE SKIP LOCKED
        """)
    List<OutboxEvent> selectClaimable(
            @Param("limit") int limit
    );

    /**
     * CAS 领取消息
     */
    @Update("""
        UPDATE outbox_event
        SET status = 'SENDING',
            lease_until = DATE_ADD(
                UTC_TIMESTAMP(3),
                INTERVAL #{leaseSeconds} SECOND
            ),
            version = version + 1
        WHERE event_id = #{eventId}
          AND version = #{version}
          AND (
              (status = 'PENDING'
               AND next_retry_at <= UTC_TIMESTAMP(3))
              OR
              (status = 'SENDING'
               AND lease_until <= UTC_TIMESTAMP(3))
          )
        """)
    int claim(
            @Param("eventId") String eventId,
            @Param("version") Long version,
            @Param("leaseSeconds") int leaseSeconds
    );

    /**
     * CAS：投递成功
     */
    @Update("""
    UPDATE outbox_event
    SET status = 'SENT',
        lease_until = NULL,
        version = version + 1
    WHERE event_id = #{eventId}
      AND status = 'SENDING'
      AND version = #{version}
    """)
    int markSent(
            @Param("eventId") String eventId,
            @Param("version") Long version
    );


    /**
     * CAS：投递失败
     */
    @Update("""
    UPDATE outbox_event
    SET status = CASE
            WHEN retry_count + 1 >= #{maxRetries}
            THEN 'DEAD'
            ELSE 'PENDING'
        END,
        retry_count = retry_count + 1,
        next_retry_at = DATE_ADD(
            UTC_TIMESTAMP(3),
            INTERVAL #{delaySeconds} SECOND
        ),
        lease_until = NULL,
        version = version + 1
    WHERE event_id = #{eventId}
      AND status = 'SENDING'
      AND version = #{version}
    """)
    int markFailed(
            @Param("eventId") String eventId,
            @Param("version") Long version,
            @Param("maxRetries") int maxRetries,
            @Param("delaySeconds") int delaySeconds
    );
}