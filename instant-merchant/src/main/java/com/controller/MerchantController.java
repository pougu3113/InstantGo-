package com.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.client.OrderClient;
import com.client.ProductClient;
import com.enums.OrderStatus;
import com.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapper.MerchantMapper;
import com.pojo.entity.Merchant;
import com.pojo.entity.Order;
import com.pojo.vo.ProductInfoVO;
import com.result.Result;
import com.service.MerchantService;
import com.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/merchant")
@PreAuthorize("hasRole('MERCHANT')")
@RequiredArgsConstructor
public class MerchantController {
    private final ProductClient productClient;
    private final OrderClient orderClient;

    private final MerchantService merchantService;
    private final ObjectMapper objectMapper;
    private final MerchantMapper merchantMapper;

    @GetMapping("/product/{product_id}/available/{add_quantity}")
    public Result addAvailable(@PathVariable long product_id, @PathVariable int add_quantity) throws JsonProcessingException {
        if (add_quantity <= 0) {
            return Result.fail(ErrorCode.PARAM_INVALID, "补货数量必须大于零");
        }
        Result product_info_result = productClient.getProductInfo(product_id);
        if (product_info_result.getData() == null) {
            return product_info_result;
        }
        ProductInfoVO infoVO = objectMapper.readValue(product_info_result.getData().toString(), ProductInfoVO.class);

        long owner_id = JwtUtil.getCurrentUserId();

        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getId, infoVO.getMerchantId())
                .eq(Merchant::getOwnerUserId, owner_id);
        Merchant merchant = merchantMapper.selectOne(queryWrapper);
        //判断商家id是否正确
        if (merchant == null){
            return Result.fail(ErrorCode.FORBIDDEN, "你不是该商品所属的商家");
        }

        return merchantService.addAvailable(product_id, add_quantity);
    }

    @GetMapping("/order/confirm/{order_no}")
    public Result confirmOrder(@PathVariable String order_no) throws JsonProcessingException {
        Order order = orderClient.getOrderByNo(order_no);

        //判断订单是否存在
        if (order == null){
            return Result.fail(ErrorCode.NOT_FOUND, "不存在此订单");
        }

        //判断订单是否已支付
        if (!order.getStatus().equals(OrderStatus.PAID.getCode())){
            return Result.fail(ErrorCode.FORBIDDEN, "此订单不能被确认");
        }

        Result product_info_result = productClient.getProductInfo(order.getProductId());
        if (product_info_result.getData() == null) {
            return product_info_result;
        }
        ProductInfoVO infoVO = objectMapper.readValue(product_info_result.getData().toString(), ProductInfoVO.class);

        long owner_id = JwtUtil.getCurrentUserId();

        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getId, infoVO.getMerchantId())
                .eq(Merchant::getOwnerUserId, owner_id);
        Merchant merchant = merchantMapper.selectOne(queryWrapper);
        //判断商家id是否正确
        if (merchant == null){
            return Result.fail(ErrorCode.FORBIDDEN, "你不是该商品所属的商家");
        }

        return merchantService.confirmOrder(order);
    }
}
