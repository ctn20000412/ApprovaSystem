package com.company.airsales.dto.receipt;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CreateReceiptDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "回款日期不能为空")
    private LocalDate receiptDate;

    @NotNull(message = "回款金额不能为空")
    @DecimalMin(value = "0.01", message = "回款金额必须大于0")
    private BigDecimal receiptAmount;

    private Integer receiptMethod;

    private String remark;
}
