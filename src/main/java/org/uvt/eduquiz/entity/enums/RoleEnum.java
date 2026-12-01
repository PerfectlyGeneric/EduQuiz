package org.uvt.eduquiz.entity.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum RoleEnum {
    ADMIN("admin"),
    PROFESSOR("professor"),
    STUDENT("student");

    private final String code;

    RoleEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
