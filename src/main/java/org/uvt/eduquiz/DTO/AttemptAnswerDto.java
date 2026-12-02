package org.uvt.eduquiz.DTO;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record AttemptAnswerDto(Long id,
                               String textAnswer,
                               Boolean correct,
                               Double pointsAwarded,
                               Long attemptId,
                               Long questionId,
                               List<AnswerOptionDto> selectedOptions) {
}
