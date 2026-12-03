package org.uvt.eduquiz.dto;

import java.util.List;

public record QuizFinalizeResponse(
        Long quizId,
        Long courseId,
        String quizTitle,
        Double finalScore,
        Double maxScore,
        Integer answeredCount,
        Integer totalQuestions,
        List<QuestionResultItem> questionResults
) {
}
