package com.company.airsales.entity.biz;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_request_approval")
public class BizRequestApproval extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long requestId;

    private Integer approvalRound;

    private Long approverId;

    private String approverName;

    private Integer approvalStatus;

    private Integer approvalType;

    private BigDecimal beforeTotalAmount;

    private BigDecimal approvedTotalAmount;

    private String approvalComment;

    private LocalDateTime approvedTime;

    private Integer hasPriceAdjust;

    private Integer hasQtyAdjust;
}
