package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PayChannel implements BaseEnum {

    MOCK(1, "模拟支付"),
    ALIPAY(2, "支付宝"),
    WECHAT(3, "微信支付");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    PayChannel(Integer code, String name) {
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
