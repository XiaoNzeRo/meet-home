package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 报修工单状态枚举。
 */
public enum RepairOrderStatus implements BaseEnum {

    WAIT_AUDIT(1, "待审核"),
    REJECTED(2, "已驳回"),
    WAIT_SCHEDULE(3, "待预约"),
    SCHEDULED(4, "已预约"),
    WAIT_ACCEPTANCE(5, "待验收"),
    COMPLETED(6, "已完成"),
    CANCELED(7, "已取消");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    RepairOrderStatus(Integer code, String name) {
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
