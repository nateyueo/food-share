package com.foodshare.utils;

import com.foodshare.common.Constants;

public final class TokenKeyUtil {

    private TokenKeyUtil() {
    }

    public static String buildUserTokenKey(Long userId) {
        return Constants.Security.TOKEN_KEY_PREFIX + userId;
    }

    public static String buildPasswordResetTicketKey(String username) {
        return Constants.Security.PASSWORD_RESET_TICKET_PREFIX + username;
    }

    public static String buildPasswordResetInvalidAfterKey(Long userId) {
        return Constants.Security.PASSWORD_RESET_INVALID_AFTER_PREFIX + userId;
    }
}