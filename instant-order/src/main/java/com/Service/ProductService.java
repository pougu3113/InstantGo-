package com.Service;

import com.event.MerchantAddProductEventMy;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.result.Result;

public interface ProductService {
    Result getInfo(long id) throws JsonProcessingException;

    void addAvailable(MerchantAddProductEventMy event, String consumptionKey);
}
