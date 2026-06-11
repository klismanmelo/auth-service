package org.acme.auth.model.enums;

public enum AgeCategory {
    CRIANCA,      // 0-12 anos
    ADOLESCENTE,  // 13-17 anos
    ADULTO,       // 18-64 anos
    SENIOR;       // 65+ anos

    public static AgeCategory fromValue(String value) {
        return valueOf(value.toUpperCase());
    }
}
