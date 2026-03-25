package com.company.airsales.vo.order;

import com.company.airsales.vo.receipt.ReceiptRecordVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class OrderDetailVO {

    private Long id;

    private String orderNo;

    private Long sourceRequestId;

    private String sourceRequestNo;

    private Long salesUserId;

    private String salesUserName;

    private Long customerId;

    private String customerName;

    private Long projectId;

    private String projectName;

    private LocalDate orderDate;

    private BigDecimal totalOrderAmount;

    private Integer orderStatus;

    private String orderStatusDesc;

    private Integer outboundStatus;

    private String outboundStatusDesc;

    private Integer receiptStatus;

    private String receiptStatusDesc;

    private BigDecimal totalOutboundAmount;

    private BigDecimal totalReceivedAmount;

    private BigDecimal unpaidAmount;

    private Long confirmUserId;

    private LocalDateTime confirmTime;

    private String remark;

    private List<OrderItemVO> items;

    private List<ReceiptRecordVO> receiptRecords;
}
