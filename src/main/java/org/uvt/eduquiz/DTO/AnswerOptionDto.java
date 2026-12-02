package org.uvt.eduquiz.DTO;

public record AnswerOptionDto(Long optionId,
                              String text,
                              Boolean correct,
                              Integer position,
                              Long questionId) {
}
