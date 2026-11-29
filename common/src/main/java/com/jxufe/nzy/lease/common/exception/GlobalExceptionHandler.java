package com.jxufe.nzy.lease.common.exception;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result handle(Exception e) {
        e.printStackTrace();

        return Result.build(e.getMessage(), ResultCodeEnum.FAIL);
    }

    @ExceptionHandler(LeaseException.class)
    public Result handle(LeaseException e) {
        e.printStackTrace();

        return Result.fail(e.getCode(), e.getMessage());
    }
}
