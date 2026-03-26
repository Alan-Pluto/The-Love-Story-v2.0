package com.lovestory.auth;

/**
 * 文件总结：
 * 基于 ThreadLocal 维护当前请求线程的登录用户ID，供业务层按需获取。
 */
public final class AuthContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    /**
     * 私有构造器，禁止实例化工具类。
     */
    private AuthContext() {
    }

    /**
     * 在当前请求线程写入已认证用户ID。
     */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /**
     * 读取当前请求线程中的用户ID。
     */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /**
     * 在请求结束后清理线程变量，避免线程复用导致串号。
     */
    public static void clear() {
        USER_ID.remove();
    }
}
