package com.company.airsales.enums;

import lombok.Getter;

@Getter
public enum OutboundStatusEnum {
    NOT_OUTBOUND(0, "未出库"),
    PARTIAL_OUTBOUND(1, "部分出库"),
    ALL_OUTBOUND(2, "已出库"),
    OUTBOUND_EXCEPTION(3, "出库异常");

    private final int code;
    private final String desc;

    OutboundStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
