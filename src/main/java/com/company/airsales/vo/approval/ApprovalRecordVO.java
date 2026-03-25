package com.company.airsales.vo.approval;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ApprovalRecordVO {

    private Long approvalId;

    private Integer approvalRound;

    private Long approverId;

    private String approverName;

    private Integer approvalStatus;

    private String approvalStatusDesc;

    private String approvalComment;

    private BigDecimal beforeTotalAmount;

    private BigDecimal approvedTotalAmount;

    private LocalDateTime approvedTime;

    private List<ApprovalRecordItemVO> items;
}
