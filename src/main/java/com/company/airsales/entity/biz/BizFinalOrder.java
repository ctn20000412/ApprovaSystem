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
@TableName("biz_final_order")
public class BizFinalOrder extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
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

    private Integer outboundStatus;

    private Integer receiptStatus;

    private BigDecimal totalOutboundAmount;

    private BigDecimal totalReceivedAmount;

    private BigDecimal unpaidAmount;

    private Long confirmUserId;

    private LocalDateTime confirmTime;

    private String remark;
}
