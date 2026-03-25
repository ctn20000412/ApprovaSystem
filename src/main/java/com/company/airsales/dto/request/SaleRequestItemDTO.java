package com.company.airsales.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SaleRequestItemDTO {

    private Long requestItemId;

    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @NotNull(message = "申请数量不能为空")
    @DecimalMin(value = "0.0001", message = "申请数量必须大于0")
    private BigDecimal applyQty;

    @NotNull(message = "申请单价不能为空")
    @DecimalMin(value = "0.01", message = "申请单价必须大于0")
    private BigDecimal applyPrice;

    private String remark;
}
