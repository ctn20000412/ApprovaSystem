package com.company.airsales.enums;

import lombok.Getter;

@Getter
public enum RequestStatusEnum {
    DRAFT(0, "草稿"),
    PENDING_APPROVAL(1, "待审核"),
    RETURNED(2, "退回补充"),
    REJECTED(3, "已驳回"),
    APPROVED(4, "审核通过"),
    PENDING_ORDER_CONFIRM(5, "待最终成交确认"),
    COMPLETED(6, "已完成"),
    CLOSED(7, "已关闭");

    private final int code;
    private final String desc;

    RequestStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
