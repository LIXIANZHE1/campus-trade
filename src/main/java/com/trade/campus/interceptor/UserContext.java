package com.trade.campus.interceptor;

/**
 * 用户上下文 —— 用 ThreadLocal 保存当前请求的用户信息
 *
 * ThreadLocal 原理：
 *   每个 HTTP 请求由 Tomcat 的一个线程处理，
 *   ThreadLocal 可以把数据绑定到"当前线程"，线程之间互不干扰。
 *
 * 在拦截器里 set，在 Controller/Service 里 get，
 * 这样任何地方都能拿到"当前是谁在操作"，不用层层传参。
 */
public class UserContext {
    private static final ThreadLocal<Long> USER_HOLDER = new ThreadLocal<>();

    public static void setCurrentUserId(Long userId) {
        USER_HOLDER.set(userId);
    }

    public static Long getCurrentUserId() {
        return USER_HOLDER.get();
    }

    /** 请求结束后必须清理，防止内存泄漏 */
    public static void clear() {
        USER_HOLDER.remove();
    }
}
