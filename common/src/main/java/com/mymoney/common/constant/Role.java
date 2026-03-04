package com.mymoney.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Role {
    ADMIN("ROLE_ADMIN"), // Administrator with full access
    USER("ROLE_USER"); // Regular user with limited access

    private String value;

    public static Role fromValue(String value) {
        if (value.startsWith("ROLE_")) {
            value = value.substring(5);
        }

        return Role.valueOf(value.toUpperCase());
    }
}
