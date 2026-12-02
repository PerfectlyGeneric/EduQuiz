package org.uvt.eduquiz.DTO;

import org.uvt.eduquiz.entity.enums.AttemptStatusEnum;

import java.sql.Time;
import java.util.Date;
import java.util.List;

public record QuizAttemptDto(Long id,
                             String startedAt,
                             String submittedAt,
                             AttemptStatusEnum status,
                             Double totalScore,
                             Integer quizId,
                             Integer userId,
                             List<AttemptAnswerDto> answers) {
}
