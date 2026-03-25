package com.company.airsales.service.biz;

import java.math.BigDecimal;

public interface StockService {

    void deductStock(Long productId, Long warehouseId, BigDecimal qty, Long operatorId);
}
