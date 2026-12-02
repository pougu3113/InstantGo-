package com.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MerchantStockConsumptionMapper {

    @Insert("""
        INSERT INTO merchant_stock_consumption (consumption_key)
        VALUES (#{consumptionKey})
        """)
    void record(@Param("consumptionKey") String consumptionKey);
}
