package com.jxufe.nzy.lease.common.exception;

import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import lombok.Data;

@Data
public class LeaseException extends RuntimeException {
    // 状态码
    private Integer code;

    public LeaseException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public LeaseException(ResultCodeEnum codeEnum) {
        this(codeEnum.getCode(), codeEnum.getMessage());
    }
}
