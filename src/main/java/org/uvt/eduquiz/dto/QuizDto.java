package org.uvt.eduquiz.dto;

public record QuizDto(
        Long id,
        String title,
        String instructions,
        Integer timeLimitMin,
        Boolean available,
        Long courseId,
        Long createdById
) {
}
