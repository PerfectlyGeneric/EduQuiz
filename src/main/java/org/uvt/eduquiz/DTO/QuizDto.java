package org.uvt.eduquiz.DTO;

public record QuizDto(Long id,
                      String title,
                      String instructions,
                      Integer timeLimitMin,
                      Integer userId,
                      Integer noQuestions
                      ) {
}
