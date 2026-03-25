package com.company.airsales.vo.report;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlySalesReportVO {

    private String statMonth;

    private BigDecimal companySalesAmount;

    private BigDecimal companyReceiptAmount;

    private BigDecimal unpaidAmount;

    private Integer orderCount;

    private BigDecimal receiptRate;
}
