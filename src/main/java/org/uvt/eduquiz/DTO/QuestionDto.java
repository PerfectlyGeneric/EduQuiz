package org.uvt.eduquiz.DTO;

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
        Integer courseId,
        Integer categoryId,
        Integer createdByUserId,
        List<AnswerOptionDto> options
) {
}
