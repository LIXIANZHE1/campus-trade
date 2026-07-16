package com.trade.campus.common;

import lombok.Getter;

/**
 * 业务异常 —— 替代直接 throw RuntimeException
 *
 * 用法：
 *   throw new BusinessException(400, "用户名已存在");
 *
 * GlobalExceptionHandler 会捕获并返回统一格式：
 *   {"code":400, "message":"用户名已存在", "data":null}
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        this(400, message);
    }
}
