package com.mhd.interview.holder;

/**
 * 用户登陆 request 后 token 存储
 *
 * @author zhao-hao-dong
 **/
public class LoginTokenContextHolder {
    private static final ThreadLocal<String> loginTokenThreadLocal = new ThreadLocal<>();

    public static void set(String token) {
        loginTokenThreadLocal.set(token);
    }

    public static String get() {
        return loginTokenThreadLocal.get();
    }

    public static void remove() {
        loginTokenThreadLocal.remove();
    }
}
