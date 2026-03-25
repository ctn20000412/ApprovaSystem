package com.company.airsales.dto.order;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class ConfirmOrderItemDTO {

    private Long sourceRequestItemId;

    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @NotNull(message = "最终成交数量不能为空")
    @DecimalMin(value = "0.0001", message = "最终成交数量必须大于0")
    private BigDecimal dealQty;

    @NotNull(message = "最终成交单价不能为空")
    @DecimalMin(value = "0.01", message = "最终成交单价必须大于0")
    private BigDecimal dealPrice;
}
