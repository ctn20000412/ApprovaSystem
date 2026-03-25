package com.company.airsales.dto.approval;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class ApproveSaleRequestDTO {

    @NotNull(message = "审核类型不能为空")
    private Integer approvalType;

    private String approvalComment;

    @Valid
    @NotEmpty(message = "审核明细不能为空")
    private List<ApprovalItemDTO> items;
}
