package com.petplatform.security;

/**
 * 安全工具类 - 获取当前登录用户信息
 */
public class SecurityUtils {

    private static final ThreadLocal<LoginUser> USER_HOLDER = new ThreadLocal<>();

    /** 设置当前登录用户 */
    public static void setLoginUser(LoginUser user) {
        USER_HOLDER.set(user);
    }

    /** 获取当前登录用户 */
    public static LoginUser getLoginUser() {
        return USER_HOLDER.get();
    }

    /** 获取当前用户ID */
    public static Long getUserId() {
        LoginUser user = getLoginUser();
        return user != null ? user.getUserId() : null;
    }

    /** 获取当前用户名 */
    public static String getUsername() {
        LoginUser user = getLoginUser();
        return user != null ? user.getUsername() : null;
    }

    /** 获取当前用户角色 */
    public static String getRole() {
        LoginUser user = getLoginUser();
        return user != null ? user.getRole() : null;
    }

    /** 判断是否已登录 */
    public static boolean isLogin() {
        return getLoginUser() != null;
    }

    /** 判断是否为管理员 */
    public static boolean isAdmin() {
        return "admin".equals(getRole());
    }

    /** 清除当前用户信息 */
    public static void clear() {
        USER_HOLDER.remove();
    }
}
