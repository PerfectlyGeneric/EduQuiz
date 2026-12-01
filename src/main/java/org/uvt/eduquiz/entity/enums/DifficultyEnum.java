package org.uvt.eduquiz.entity.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum DifficultyEnum {
    EASY("easy"),
    MEDIUM("medium"),
    HARD("hard");


    private final String code;

    DifficultyEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
