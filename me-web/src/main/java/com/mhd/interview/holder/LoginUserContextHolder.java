package com.mhd.interview.holder;

import com.mhd.interview.interceptor.AuthVO;

/**
 * @author zhao-hao-dong
 **/
public class LoginUserContextHolder {
    private static final ThreadLocal<AuthVO> loginUserThreadLocal = new ThreadLocal<>();

    public static void set(AuthVO loginUser) {
        loginUserThreadLocal.set(loginUser);
    }

    public static AuthVO get() {
        return loginUserThreadLocal.get();
    }

    public static Long getCurrentUserId() {
        if (get() == null) {
            return null;
        }
        return get().getId();
    }

    public static void remove() {
        loginUserThreadLocal.remove();
    }
}
