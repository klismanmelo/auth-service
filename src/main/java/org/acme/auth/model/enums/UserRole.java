package org.acme.auth.model.enums;

public enum UserRole {
    CLIENTE, PROMOTER, ADMIN;

    public static UserRole fromValue(String value) {
        return valueOf(value.toUpperCase());
    }
}
