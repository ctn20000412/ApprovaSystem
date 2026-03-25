package com.company.airsales.entity.biz;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_sale_request")
public class BizSaleRequest extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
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

    private Integer approvalStatus;

    private Integer finalConfirmStatus;

    private Long currentApproverId;

    private LocalDateTime submitTime;

    private LocalDateTime approvedTime;

    private String remark;
}
