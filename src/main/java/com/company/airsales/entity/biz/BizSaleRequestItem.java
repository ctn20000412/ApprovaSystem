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
@TableName("biz_sale_request_item")
public class BizSaleRequestItem extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long requestId;

    private Integer lineNo;

    private Long productId;

    private String productCode;

    private String productName;

    private String productModel;

    private String unit;

    private BigDecimal applyQty;

    private BigDecimal applyPrice;

    private BigDecimal applyAmount;

    private String remark;
}
