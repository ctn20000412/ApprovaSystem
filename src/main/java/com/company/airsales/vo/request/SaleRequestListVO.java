package com.company.airsales.vo.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SaleRequestListVO {

    private Long id;

    private String requestNo;

    private Long salesUserId;

    private String salesUserName;

    private Long customerId;

    private String customerName;

    private Long projectId;

    private String projectName;

    private LocalDate requestDate;

    private BigDecimal totalRequestAmount;

    private Integer requestStatus;

    private String requestStatusDesc;

    private Integer approvalStatus;

    private String approvalStatusDesc;

    private LocalDateTime submitTime;
}
