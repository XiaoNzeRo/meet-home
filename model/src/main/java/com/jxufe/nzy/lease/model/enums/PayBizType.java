package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PayBizType implements BaseEnum {

    SIGNING_RENT(1, "签约首付"),
    MONTHLY_RENT(2, "月租账单"),
    WATER(3, "水费"),
    ELECTRIC(4, "电费"),
    PROPERTY(5, "物业费");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    PayBizType(Integer code, String name) {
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
     * 将 code 转换为 PayBizType，若为空或不匹配则返回 null
     */
    public static PayBizType parseBizType(Integer code) {
        if (code == null) {
            return null;
        }
        for (PayBizType item : PayBizType.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }
}
