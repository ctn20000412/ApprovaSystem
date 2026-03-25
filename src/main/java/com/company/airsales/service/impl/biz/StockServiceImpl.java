package com.company.airsales.service.impl.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.airsales.common.exception.BizException;
import com.company.airsales.entity.biz.InvStock;
import com.company.airsales.mapper.biz.InvStockMapper;
import com.company.airsales.service.biz.StockService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final InvStockMapper stockMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long productId, Long warehouseId, BigDecimal qty, Long operatorId) {
        InvStock stock = stockMapper.selectOne(new LambdaQueryWrapper<InvStock>()
            .eq(InvStock::getProductId, productId)
            .eq(InvStock::getWarehouseId, warehouseId));
        if (stock == null) {
            throw new BizException("STOCK_NOT_FOUND", "库存记录不存在");
        }
        if (stock.getAvailableQty().compareTo(qty) < 0) {
            throw new BizException("STOCK_NOT_ENOUGH", "库存不足");
        }
        stock.setAvailableQty(stock.getAvailableQty().subtract(qty));
        stock.setCurrentQty(stock.getCurrentQty().subtract(qty));
        stockMapper.updateById(stock);
    }
}
