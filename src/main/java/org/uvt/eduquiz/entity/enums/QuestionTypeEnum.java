package org.uvt.eduquiz.entity.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum QuestionTypeEnum {
    SINGLE_CHOICE("single_choice"),
    MULTIPLE_CHOICE("multiple_choice"),
    TEXT("text");

    private final String code;

    QuestionTypeEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
