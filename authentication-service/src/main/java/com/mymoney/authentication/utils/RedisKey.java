package com.mymoney.authentication.utils;

public class RedisKey {
    public final static String REFRESH_TOKEN_WHITELIST = "refresh_token_whitelist";

    public static String getUserKey(String userId, String keyType) {
        return "user:" + userId + ":" + keyType;
    }
}
