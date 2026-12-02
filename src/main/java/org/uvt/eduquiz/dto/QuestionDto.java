package org.uvt.eduquiz.dto;

import org.uvt.eduquiz.entity.enums.DifficultyEnum;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;

import java.util.List;

public record QuestionDto(
        Long id,
        QuestionTypeEnum type,
        String text,
        String rightAnswer,
        DifficultyEnum difficulty,
        Integer points,
        String explanation,
        Long courseId,
        Long categoryId,
        Long createdById,
        List<AnswerOptionDto> options
) {
}
