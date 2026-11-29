package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 帖子举报处理状态。
 */
public enum PostReportStatus implements BaseEnum {

    PENDING(0, "待处理"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已驳回");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    PostReportStatus(Integer code, String name) {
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
