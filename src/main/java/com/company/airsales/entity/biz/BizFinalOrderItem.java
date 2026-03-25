package com.company.airsales.entity.biz;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_final_order_item")
public class BizFinalOrderItem extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long orderId;

    private Integer lineNo;

    private Long sourceRequestItemId;

    private Long productId;

    private String productCode;

    private String productName;

    private String productModel;

    private String unit;

    private BigDecimal dealQty;

    private BigDecimal dealPrice;

    private BigDecimal dealAmount;

    private BigDecimal outboundQty;

    private BigDecimal pendingOutboundQty;

    private String remark;
}
