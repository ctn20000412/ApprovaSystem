package com.company.airsales.vo.approval;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ApprovalRecordItemVO {

    private Long requestItemId;

    private BigDecimal applyQty;

    private BigDecimal approvedQty;

    private BigDecimal applyPrice;

    private BigDecimal approvedPrice;
}
