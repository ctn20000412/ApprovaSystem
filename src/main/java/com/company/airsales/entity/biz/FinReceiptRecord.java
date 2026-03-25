package com.company.airsales.entity.biz;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_receipt_record")
public class FinReceiptRecord extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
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

    private String remark;
}
