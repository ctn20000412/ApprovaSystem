package com.company.airsales.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitSaleRequestDTO {

    @NotNull(message = "版本号不能为空")
    private Integer version;
}
