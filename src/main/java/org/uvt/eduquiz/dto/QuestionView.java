package org.uvt.eduquiz.dto;

import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;

import java.util.List;

public record QuestionView(
        Integer numQuestion,
        Integer totalQuestions,
        String text,
        Double points,
        QuestionTypeEnum type,
        List<String> options,
        String previousAnswer
) {
}
