package com.company.airsales.enums;

import lombok.Getter;

@Getter
public enum OrderStatusEnum {
    PENDING_GENERATE(0, "待生成"),
    GENERATED(1, "已生成"),
    EXECUTING(2, "执行中"),
    COMPLETED(3, "已完成"),
    CANCELED(4, "已取消");

    private final int code;
    private final String desc;

    OrderStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
