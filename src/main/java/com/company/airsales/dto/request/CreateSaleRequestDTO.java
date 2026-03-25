package com.company.airsales.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class CreateSaleRequestDTO {

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotNull(message = "申请日期不能为空")
    private LocalDate requestDate;

    private String remark;

    @Valid
    @NotEmpty(message = "申请明细不能为空")
    private List<SaleRequestItemDTO> items;
}
