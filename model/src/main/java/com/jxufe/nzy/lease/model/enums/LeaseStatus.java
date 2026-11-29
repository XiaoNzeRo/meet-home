package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;

public enum LeaseStatus implements BaseEnum {

    SIGNING(1, "签约待确认"),
    SIGNED(2, "已签约"),
    CANCELED(3, "已取消"),
    EXPIRED(4, "已到期"),
    WITHDRAWING(5, "退租待确认"),
    WITHDRAWN(6, "已退租"),
    RENEWING(7, "续约待确认"),
    ILLEGAL(8, "非法租约"),
    WAITING_PAYMENT(9, "待付款");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    LeaseStatus(Integer code, String name) {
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
     * 根据租约状态判断房间是否已经有人入住
     * @param status 租约状态
     * @return 是否入住
     */
    public static boolean isCheckIn(LeaseStatus status) {
        List<LeaseStatus> target = Arrays.asList(SIGNED, WITHDRAWING, RENEWING, WAITING_PAYMENT);

        return target.contains(status);
    }

    /**
     * 获取所有表示房间已有人入住的状态
     * @return 所有表示房间已有人入住的状态
     */
    public static List<LeaseStatus> getOccupiedStatuses() {
        return Arrays.asList(SIGNED, WITHDRAWING, RENEWING, WAITING_PAYMENT);
    }

}
