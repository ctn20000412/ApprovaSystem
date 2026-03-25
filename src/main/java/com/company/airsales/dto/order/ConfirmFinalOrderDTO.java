package com.company.airsales.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class ConfirmFinalOrderDTO {

    @NotNull(message = "申请ID不能为空")
    private Long requestId;

    @NotNull(message = "最终成交日期不能为空")
    private LocalDate orderDate;

    private String remark;

    @Valid
    @NotEmpty(message = "最终成交明细不能为空")
    private List<ConfirmOrderItemDTO> items;
}
