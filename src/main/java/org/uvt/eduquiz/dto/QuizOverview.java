package org.uvt.eduquiz.dto;

import java.util.List;

public record QuizOverview(Long id,
                           Long courseId,
                           String title,
                           String instructions,
                           Integer timeLimitMitn,
                           Integer totalQuestions,
                           Integer totalPoints,
                           List<Integer> questionPoints) {
}
