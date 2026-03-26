package com.lovestory.common.exception;

import lombok.Getter;

@Getter
/**
 * 文件总结：
 * 业务异常定义，向上层统一传递业务错误码与可展示错误信息。
 */
public class BusinessException extends RuntimeException {
    private final int code;

    /**
     * 使用默认业务错误码构建异常。
     */
    public BusinessException(String message) {
        super(message);
        this.code = 4000;
    }

    /**
     * 按指定业务错误码构建异常。
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
