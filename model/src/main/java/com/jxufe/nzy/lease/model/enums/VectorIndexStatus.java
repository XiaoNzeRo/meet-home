package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 向量索引状态枚举。
 * 用于表示索引创建/更新的执行状态，便于后台管理展示与筛选。
 */
public enum VectorIndexStatus implements BaseEnum {

    /**
     * 未生成（尚未创建向量索引）。
     */
    NOT_INDEXED(0, "未生成"),

    /**
     * 处理中（向量生成中）。
     */
    PROCESSING(1, "处理中"),

    /**
     * 已生成（向量索引正常）。
     */
    SUCCESS(2, "已生成"),

    /**
     * 生成失败（最近一次索引失败）。
     */
    FAILED(3, "生成失败");

    /**
     * 枚举值（入库保存的 code）。
     */
    @EnumValue
    @JsonValue
    private final Integer code;

    /**
     * 枚举显示名称（前端展示 label）。
     */
    private final String name;

    VectorIndexStatus(Integer code, String name) {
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
