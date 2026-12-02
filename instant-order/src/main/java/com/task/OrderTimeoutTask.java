package com.task;

import com.Service.Impl.OrderTimeoutService;
import com.mapper.OrderMapper;
import com.pojo.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderTimeoutTask {

    private final OrderMapper orderMapper;

    private final OrderTimeoutService orderTimeoutService;

    /**
     * 每隔5秒扫描一次超时订单
     */
    @Scheduled(fixedDelay = 5000)
    public void cancelExpiredOrders() {

        List<Order> orders =
                orderMapper.selectExpiredOrders(100);

        if (orders.isEmpty()) {
            return;
        }

        log.info("发现 {} 个超时订单", orders.size());

        for (Order order : orders) {

            try {
                orderTimeoutService.cancelOrder(
                        order.getOrderNo()
                );
            } catch (Exception e) {
                log.error(
                        "订单超时取消失败：{}",
                        order.getOrderNo(),
                        e
                );
            }
        }
    }
}