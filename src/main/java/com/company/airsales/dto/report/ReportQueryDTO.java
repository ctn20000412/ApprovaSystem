package com.company.airsales.dto.report;

import com.company.airsales.common.model.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ReportQueryDTO extends PageQuery {

    private String statMonth;

    private Long salesUserId;

    private Long customerId;

    private Long projectId;

    private Long productId;

    private String keyword;
}
