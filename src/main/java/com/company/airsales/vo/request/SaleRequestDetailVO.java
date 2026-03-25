package com.company.airsales.vo.request;

import com.company.airsales.vo.approval.ApprovalRecordVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class SaleRequestDetailVO {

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

    private Integer finalConfirmStatus;

    private Long currentApproverId;

    private LocalDateTime submitTime;

    private LocalDateTime approvedTime;

    private String remark;

    private List<SaleRequestItemVO> items;

    private List<ApprovalRecordVO> approvalRecords;
}
