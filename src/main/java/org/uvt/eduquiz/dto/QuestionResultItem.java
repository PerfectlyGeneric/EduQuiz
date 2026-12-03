package org.uvt.eduquiz.dto;

public record QuestionResultItem(Integer numQuestion, String questionText, String studentAnswer, Boolean correct, Double pointsAwarded, Double maxPoints, String explanation) {
}
