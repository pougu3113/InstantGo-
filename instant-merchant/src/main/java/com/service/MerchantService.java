package com.service;

import com.pojo.entity.Order;
import com.result.Result;

public interface MerchantService {
    Result addAvailable(long productId, int addQuantity);

    Result confirmOrder(Order order);
}
