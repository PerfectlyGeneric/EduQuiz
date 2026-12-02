package org.uvt.eduquiz.dto;

public record AnswerOptionDto(
        Long id,
        String text,
        Boolean correct,
        Integer position
) {
}
