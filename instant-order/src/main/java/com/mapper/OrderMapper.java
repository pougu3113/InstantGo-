package com.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pojo.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    @Select("""
        SELECT o.*
        FROM orders o
        JOIN product p ON p.id = o.product_id
        JOIN merchant m ON m.id = p.merchant_id
        WHERE o.order_no = #{orderNo}
          AND m.owner_user_id = #{ownerUserId}
        """)
    Order selectOwnedByMerchant(@Param("orderNo") String orderNo, @Param("ownerUserId") Long ownerUserId);

    @Update("""
        UPDATE orders o
        JOIN product p ON p.id = o.product_id
        JOIN merchant m ON m.id = p.merchant_id
        SET o.status = 'FULFILLING'
        WHERE o.order_no = #{orderNo}
          AND m.owner_user_id = #{ownerUserId}
          AND o.status = 'PAID'
        """)
    int confirmOwnedByMerchant(@Param("orderNo") String orderNo, @Param("ownerUserId") Long ownerUserId);

    @Select("""
    SELECT *
    FROM orders
    WHERE status = 'PENDING_PAYMENT'
      AND pay_deadline_at <= UTC_TIMESTAMP(3)
    ORDER BY pay_deadline_at ASC
    LIMIT #{limit}
    """)
    List<Order> selectExpiredOrders(@Param("limit") int limit);

    @Update("""
    UPDATE orders
    SET status = 'CANCELLED'
    WHERE order_no = #{orderNo}
      AND status = 'PENDING_PAYMENT'
      AND pay_deadline_at <= UTC_TIMESTAMP(3)
    """)
    int cancelIfExpired(@Param("orderNo") String orderNo);
}
