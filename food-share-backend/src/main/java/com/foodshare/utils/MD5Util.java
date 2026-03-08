package com.foodshare.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class MD5Util {

    private static final int BYTE_MASK = 0xFF;
    private static final int HEX_MIN_LENGTH = 2;
    private static final char HEX_PADDING_CHAR = '0';

    private MD5Util() {
    }

    public static String encrypt(String source) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            byte[] digest = messageDigest.digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte value : digest) {
                String hex = Integer.toHexString(value & BYTE_MASK);
                if (hex.length() < HEX_MIN_LENGTH) {
                    builder.append(HEX_PADDING_CHAR);
                }
                builder.append(hex);
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("MD5算法不可用", exception);
        }
    }
}
