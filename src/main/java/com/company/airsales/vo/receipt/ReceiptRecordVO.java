package com.company.airsales.vo.receipt;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class ReceiptRecordVO {

    private Long id;

    private String receiptNo;

    private Long orderId;

    private String orderNo;

    private Long salesUserId;

    private String salesUserName;

    private Long customerId;

    private String customerName;

    private Long projectId;

    private String projectName;

    private LocalDate receiptDate;

    private BigDecimal receiptAmount;

    private Integer receiptMethod;

    private Integer receiptStatus;

    private String receiptStatusDesc;

    private String remark;
}
