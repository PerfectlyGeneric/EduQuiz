package org.uvt.eduquiz.dto;

public record AnswerSubmissionResponse(Boolean correct, String message, String explanation, Double pointsAwarded) {
}
