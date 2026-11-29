package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PayOrderStatus implements BaseEnum {

    PENDING(1, "待支付"),
    PAID(2, "已支付"),
    CLOSED(3, "已关闭");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    PayOrderStatus(Integer code, String name) {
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

    /**
     * 将 code 转换为 PayOrderStatus，若为空或不匹配则返回 null
     */
    public static PayOrderStatus parseStatus(Integer code) {
        if (code == null) {
            return null;
        }

        for (PayOrderStatus item : PayOrderStatus.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }

        return null;
    }
}
