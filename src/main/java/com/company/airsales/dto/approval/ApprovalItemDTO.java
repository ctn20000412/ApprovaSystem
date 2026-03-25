package com.company.airsales.dto.approval;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class ApprovalItemDTO {

    @NotNull(message = "申请明细ID不能为空")
    private Long requestItemId;

    @NotNull(message = "批准数量不能为空")
    @DecimalMin(value = "0.0001", message = "批准数量必须大于0")
    private BigDecimal approvedQty;

    @NotNull(message = "批准价格不能为空")
    @DecimalMin(value = "0.01", message = "批准价格必须大于0")
    private BigDecimal approvedPrice;
}
