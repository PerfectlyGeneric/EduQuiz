package org.uvt.eduquiz.entity.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum AttemptStatusEnum {
    IN_PROGRESS("in_progress"),
    SUBMITTED("submitted");


    private final String code;

    AttemptStatusEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

}
