package com.lovestory.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
/**
 * 文件总结：
 * 统一接口响应模型，封装状态码、消息与业务数据。
 */
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    /**
     * 构建携带业务数据的成功响应。
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "ok", data);
    }

    /**
     * 构建不含业务数据的成功响应。
     */
    public static ApiResponse<Void> success() {
        return new ApiResponse<>(0, "ok", null);
    }

    /**
     * 构建统一失败响应。
     */
    public static ApiResponse<Void> fail(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
