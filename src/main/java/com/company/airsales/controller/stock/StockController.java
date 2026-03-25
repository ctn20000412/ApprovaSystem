package com.company.airsales.controller.stock;

import com.company.airsales.common.model.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stocks")
public class StockController {

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) Long warehouseId,
                                                 @RequestParam(required = false) Long productId,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Boolean lowStockOnly) {
        return ApiResponse.success(Map.of(
            "warehouseId", warehouseId,
            "productId", productId,
            "keyword", keyword == null ? "" : keyword,
            "lowStockOnly", lowStockOnly == null ? Boolean.FALSE : lowStockOnly
        ));
    }
}
