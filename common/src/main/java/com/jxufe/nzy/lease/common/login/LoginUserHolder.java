package com.jxufe.nzy.lease.common.login;

// 将解析得到的用户信息存入 ThreadLocal 中，方便下一次使用
public class LoginUserHolder {
    private static ThreadLocal<LoginUser> threadLocal = new ThreadLocal<>();

    public static void set(LoginUser loginUser) {
        threadLocal.set(loginUser);
    }

    public static LoginUser get() {
        return threadLocal.get();
    }

    public static void clear() {
        threadLocal.remove();
    }
}
