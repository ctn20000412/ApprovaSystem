package com.company.airsales.enums;

import lombok.Getter;

@Getter
public enum ApprovalStatusEnum {
    NOT_APPROVED(0, "未审核"),
    IN_PROGRESS(1, "审核中"),
    APPROVED(2, "通过"),
    APPROVED_WITH_ADJUSTMENT(3, "调整后通过"),
    REJECTED(4, "驳回"),
    RETURNED(5, "退回补充");

    private final int code;
    private final String desc;

    ApprovalStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
