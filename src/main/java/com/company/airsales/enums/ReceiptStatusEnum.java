package com.company.airsales.enums;

import lombok.Getter;

@Getter
public enum ReceiptStatusEnum {
    NOT_RECEIVED(0, "未回款"),
    PARTIAL_RECEIVED(1, "部分回款"),
    RECEIVED(2, "已回款"),
    OVERDUE(3, "逾期未回款");

    private final int code;
    private final String desc;

    ReceiptStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
