package com.company.airsales.vo.request;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class SaleRequestItemVO {

    private Long id;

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
