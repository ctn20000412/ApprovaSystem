package com.company.airsales.vo.order;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class OrderItemVO {

    private Long id;

    private Long productId;

    private String productCode;

    private String productName;

    private String productModel;

    private String unit;

    private BigDecimal dealQty;

    private BigDecimal dealPrice;

    private BigDecimal dealAmount;

    private BigDecimal outboundQty;

    private BigDecimal pendingOutboundQty;
}
