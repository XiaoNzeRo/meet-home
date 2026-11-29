package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LeaseRenewalStatus implements BaseEnum {

    PENDING(1, "待确认"),
    CONFIRMED(2, "已确认"),
    APPLIED(3, "已应用"),
    CANCELED(4, "已取消"),
    REJECTED(5, "已拒绝");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    LeaseRenewalStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getName() {
        return this.name;
    }
}
