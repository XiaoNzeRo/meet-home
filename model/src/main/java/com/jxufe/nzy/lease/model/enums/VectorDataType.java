package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 向量数据类型枚举。
 * 用于标识向量的来源类型（房间/文档），保证前后端一致性。
 */
public enum VectorDataType implements BaseEnum {

    /**
     * 房间向量。
     */
    ROOM(1, "房间向量"),

    /**
     * 文档向量（上传文档）。
     */
    DOCUMENT(2, "文档向量");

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

    VectorDataType(Integer code, String name) {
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
