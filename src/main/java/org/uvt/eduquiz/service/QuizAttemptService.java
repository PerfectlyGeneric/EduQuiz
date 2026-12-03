package org.uvt.eduquiz.service;

import org.uvt.eduquiz.dto.AnswerSubmissionResponse;
import org.uvt.eduquiz.dto.QuestionView;
import org.uvt.eduquiz.dto.QuizFinalizeResponse;
import org.uvt.eduquiz.dto.SubmitAnswerRequest;

public interface QuizAttemptService {

    QuestionView getQuestionView(Long courseId, Long quizId, Integer numQuestion);

    AnswerSubmissionResponse submitAnswer(
            Long courseId,
            Long quizId,
            Integer numQuestion,
            SubmitAnswerRequest request
    );

    QuizFinalizeResponse finalizeQuiz(Long courseId, Long quizId);
}
