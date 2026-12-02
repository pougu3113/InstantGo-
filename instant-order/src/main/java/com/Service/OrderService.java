package com.Service;

import com.event.DeliveryCompletedEventMy;
import com.event.UserOrderCreateEventMy;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.result.Result;

public interface OrderService {
    Result GetOrder(int productId, int quantity) throws JsonProcessingException;

    void ProcessOrder(UserOrderCreateEventMy event);

    Result Paid(String orderNo);

    int Confirm(String order_no);

    void Completed(DeliveryCompletedEventMy event);
}
