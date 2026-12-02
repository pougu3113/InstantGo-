package com.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mapper.OrderMapper;
import com.mapper.ProductMapper;
import com.pojo.entity.Order;
import com.pojo.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderTimeoutService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final StockCacheService stockCacheService;


    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo) {

        // 1. 查询订单，获取商品及数量信息
        Order order = orderMapper.selectById(orderNo);

        if (order == null) {
            return;
        }

        // 2. CAS 取消订单
        int rows = orderMapper.cancelIfExpired(orderNo);

        if (rows == 0) {
            log.info("订单已支付、已取消或尚未超时：{}", orderNo);
            return;
        }

        // 3. 只有成功取消的订单才能释放库存


        LambdaUpdateWrapper<Product> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Product::getId, order.getProductId())
                .setSql("available_stock = available_stock + {0}", order.getQuantity());

        if (productMapper.update(updateWrapper) != 1) {
            throw new IllegalStateException("释放超时订单库存失败，orderNo=" + orderNo);
        }
        stockCacheService.increaseAfterCommit(order.getProductId(), order.getQuantity());
    }
}
