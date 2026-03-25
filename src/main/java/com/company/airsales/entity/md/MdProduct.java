package com.company.airsales.entity.md;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("md_product")
public class MdProduct extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String productCode;

    private String productName;

    private Long productCategoryId;

    private String productModel;

    private String productSpec;

    private String unit;

    private BigDecimal guidePrice;

    private BigDecimal minPrice;

    private Integer status;

    private String remark;
}
