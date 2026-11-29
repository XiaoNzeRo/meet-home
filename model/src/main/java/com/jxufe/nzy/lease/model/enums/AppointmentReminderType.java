package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预约提醒类型枚举。
 */
@AllArgsConstructor
@Getter
public enum AppointmentReminderType implements BaseEnum {

    /**
     * 预约前 24 小时提醒。
     */
    BEFORE_24_HOURS(1, "预约前24小时提醒"),

    /**
     * 预约前 2 小时提醒。
     */
    BEFORE_2_HOURS(2, "预约前2小时提醒");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;
}
