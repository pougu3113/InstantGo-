package com.service;

import com.event.DeliveryCreateEventMy;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.result.Result;

public interface DeliveryService {
    void createDelivery(DeliveryCreateEventMy event);

    Result getOrder(String orderNo) throws JsonProcessingException;

    Result confirmOrder(String orderNo);
}
