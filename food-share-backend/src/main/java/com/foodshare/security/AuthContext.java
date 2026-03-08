package com.foodshare.security;

import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;

public final class AuthContext {

    private static final ThreadLocal<AuthUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(AuthUser authUser) {
        HOLDER.set(authUser);
    }

    public static AuthUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        AuthUser authUser = HOLDER.get();
        if (authUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return authUser.userId();
    }

    public static boolean isAdmin() {
        AuthUser authUser = HOLDER.get();
        return authUser != null && Integer.valueOf(Constants.UserRole.ADMIN).equals(authUser.role());
    }

    public static void clear() {
        HOLDER.remove();
    }
}
