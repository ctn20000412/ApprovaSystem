package com.company.airsales.dto.order;

import com.company.airsales.common.model.PageQuery;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrderQueryDTO extends PageQuery {

    private String orderNo;

    private String sourceRequestNo;

    private Long salesUserId;

    private Long customerId;

    private Long projectId;

    private Integer orderStatus;

    private Integer outboundStatus;

    private Integer receiptStatus;

    private LocalDate dateStart;

    private LocalDate dateEnd;
}
