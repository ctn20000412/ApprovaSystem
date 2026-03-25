package com.company.airsales.vo.report;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DimensionStatVO {

    private Long dimensionId;

    private String dimensionName;

    private BigDecimal salesAmount;

    private BigDecimal receiptAmount;

    private BigDecimal unpaidAmount;

    private BigDecimal productQty;

    private Integer orderCount;
}
