package org.uvt.eduquiz.dto;

import java.util.List;

public record QuizDto(
        Long id,
        String title,
        String instructions,
        Integer timeLimitMin,
        Boolean available,
        Long courseId,
        Long createdById,
        List<QuizQuestionDto> questions
) {
}
