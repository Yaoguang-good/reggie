package com.example.demo.common;

/**
 * 当前登录用户 ID（员工或用户），由登录拦截器写入，Service 层读取。
 */
public class BaseContext {

    private static final ThreadLocal<Long> CONTEXT = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        CONTEXT.set(id);
    }

    public static Long getCurrentId() {
        return CONTEXT.get();
    }

    public static void removeCurrentId() {
        CONTEXT.remove();
    }
}
