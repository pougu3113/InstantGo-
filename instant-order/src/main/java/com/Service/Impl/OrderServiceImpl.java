package com.Service.Impl;

import com.Service.OrderService;
import com.Service.ProductService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.constant.RedisConstants;
import com.enums.OrderStatus;
import com.enums.OutboxEventType;
import com.event.DeliveryCompletedEventMy;
import com.event.UserOrderCreateEventMy;
import com.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapper.OrderMapper;
import com.mapper.OutboxEventMapper;
import com.mapper.ProductMapper;
import com.pojo.entity.Order;
import com.pojo.entity.OutboxEvent;
import com.pojo.entity.Product;
import com.pojo.vo.OrderCreateVO;
import com.pojo.vo.ProductInfoVO;
import com.result.Result;
import com.util.JwtUtil;
import com.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final StockCacheService stockCacheService;
    private final RedisUtil redisUtil;
    private final ProductMapper productMapper;
    private final OutboxEventMapper outboxEventMapper;
    private final ObjectMapper objectMapper;
    private final OrderMapper orderMapper;
    private final ProductService productService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result GetOrder(int productId, int quantity) throws JsonProcessingException {
        //用户id
        long user_id = JwtUtil.getCurrentUserId();

        //当前所取商品数量在Redis的缓存
        String redis_key = RedisConstants.PRODUCT_AVAILABLE_PREFIX + productId;

        String s = stockCacheService.getOrLoad(productId);

        //判断是否为空值:数据库不存在该商品,解决缓存穿透问题
        if (s.isEmpty()){
            return Result.fail(ErrorCode.NOT_FOUND, "不存在该商品");
        }

        // 确保当前存在 Spring 事务
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("当前不存在有效事务");
        }

        Long deducted = redisUtil.deductStock(redis_key, quantity);
        if (deducted == null) {
            throw new IllegalStateException("Redis 扣减库存未返回结果");
        }
        if (deducted == 0L) {
            return Result.fail(ErrorCode.STOCK_NOT_ENOUGH);
        }

        // 注册事务完成回调
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        // 只有事务回滚才补偿 Redis 库存
                        if (status == STATUS_ROLLED_BACK) {

                            try {
                                redisUtil.addStock(redis_key, quantity);
                            } catch (Exception e) {
                                log.error("Redis库存补偿失败，productId={}", productId, e);
                            }
                        }
                    }
                });

        //查询商品单价
        ProductInfoVO infoVO = objectMapper.readValue(productService.getInfo(productId).getData().toString()
                , ProductInfoVO.class);

        //获得单价
        BigDecimal price = infoVO.getPrice();
        //将订单消息存入outbox
        OutboxEvent event = new OutboxEvent();
        // 生成事件唯一 ID,用于消息幂等
        event.setEventId(UUID.randomUUID().toString());
        //生产订单号,用于订单查询
        event.setOrderNo(UUID.randomUUID().toString());
        event.setUserId(user_id);
        event.setProductId(Integer.valueOf(productId).longValue());
        event.setQuantity(quantity);
        event.setTotalAmount(price.multiply(new BigDecimal(quantity)));
        event.setEventType(OutboxEventType.USER_ORDER_CREATE.getCode());
        int rows = outboxEventMapper.insert(event);

        if (rows != 1) {
            throw new IllegalStateException("Outbox 插入失败");
        }

        OrderCreateVO orderCreateVO = new OrderCreateVO();
        BeanUtils.copyProperties(event, orderCreateVO);

        return Result.success(objectMapper.writeValueAsString(orderCreateVO));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ProcessOrder(UserOrderCreateEventMy event) {
        Order order = new Order();

        order.setOrderNo(event.getOrderNo());
        order.setProductId(event.getProductId());
        order.setUserId(event.getUserId());
        order.setQuantity(event.getQuantity());
        order.setTotalAmount(event.getTotalAmount());
        order.setPayDeadlineAt(LocalDateTime.now(ZoneOffset.UTC).plusMinutes(15));
        // 设置初始订单状态
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());



        int insert = orderMapper.insert(order);

        //更改商品状态
        LambdaUpdateWrapper<Product> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Product::getId, order.getProductId())
                .setSql("available_stock = available_stock - {0}",order.getQuantity());

        int update = productMapper.update(updateWrapper);

        if (update == 1){
            log.info("商品数量成功扣除");
        }

        if (update == 0){
            log.info("商品更新失败!");
        }


        if (insert == 0){
            log.info("该订单已经处理过!");
        }
    }

    @Override
    @Transactional
    public Result Paid(String orderNo) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getOrderNo, orderNo);

        Order order = orderMapper.selectOne(queryWrapper);

        if (order == null){
            return Result.fail(ErrorCode.NOT_FOUND, "订单号不存在");
        }

        Long userId = JwtUtil.getCurrentUserId();

        if (!userId.equals(order.getUserId())){
            return Result.fail(ErrorCode.FORBIDDEN, "这不是你的订单");
        }

        if (!OrderStatus.PENDING_PAYMENT.getCode().equals(order.getStatus())) {
            return Result.fail(ErrorCode.ORDER_STATUS_ERROR, "订单目前不支持支付");
        }

        LocalDateTime deadline = order.getPayDeadlineAt();
        if (deadline == null || !deadline.isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            return Result.fail(ErrorCode.PAYMENT_TIMEOUT);
        }

        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<>();

        updateWrapper.set(Order::getStatus, OrderStatus.PAID.getCode())
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
                .eq(Order::getStatus, OrderStatus.PENDING_PAYMENT.getCode())
                .apply("pay_deadline_at > UTC_TIMESTAMP(3)");

        int update = orderMapper.update(updateWrapper);

        if (update == 0){
            return Result.fail(ErrorCode.ORDER_STATUS_ERROR, "订单状态已变化或支付已超时");
        }

        return Result.success(orderNo);
    }

    @Override
    @Transactional
    public int Confirm(String orderNo) {
        int updated = orderMapper.confirmOwnedByMerchant(orderNo, JwtUtil.getCurrentUserId());
        if (updated == 0) {
            return 0;
        }

        Order order = orderMapper.selectById(orderNo);
        OutboxEvent event = new OutboxEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setOrderNo(orderNo);
        event.setUserId(order.getUserId());
        event.setEventType(OutboxEventType.DELIVERY_CREATE.getCode());
        if (outboxEventMapper.insert(event) != 1) {
            throw new IllegalStateException("写入配送创建事件失败，orderNo=" + orderNo);
        }
        return updated;
    }

    @Override
    @Transactional
    public void Completed(DeliveryCompletedEventMy event) {
        String order_no = event.getOrderNo();

        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<>();

        updateWrapper.set(Order::getStatus, OrderStatus.COMPLETED.getCode())
                .eq(Order::getOrderNo, order_no)
                .eq(Order::getStatus, OrderStatus.FULFILLING.getCode());

        int update = orderMapper.update(updateWrapper);

        if (update == 0){
            log.info("订单更新失败");
        }
    }
}
