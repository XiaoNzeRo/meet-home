package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 帖子状态枚举。
 */
public enum PostStatus implements BaseEnum {

    NORMAL(0, "正常"),
    BANNED(2, "已封禁");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    PostStatus(Integer code, String name) {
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
