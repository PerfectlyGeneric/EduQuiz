package org.uvt.eduquiz.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.uvt.eduquiz.dto.AnswerSubmissionResponse;
import org.uvt.eduquiz.dto.QuestionView;
import org.uvt.eduquiz.dto.SubmitAnswerRequest;
import org.uvt.eduquiz.service.QuizAttemptService;

@RestController
@RequestMapping("/api/courses/{courseId}/quizes/{quizId}/questions")
public class QuestionsController {

    private final QuizAttemptService quizAttemptService;

    public QuestionsController(QuizAttemptService quizAttemptService) {
        this.quizAttemptService = quizAttemptService;
    }

    @GetMapping({"/{numQuestion}", "/{numQuestion}/"})
    public ResponseEntity<QuestionView> getQuestionOverview(
            @PathVariable Long courseId,
            @PathVariable Long quizId,
            @PathVariable Integer numQuestion
    ) {
        return ResponseEntity.ok(quizAttemptService.getQuestionView(courseId, quizId, numQuestion));
    }

    @PostMapping({"/{numQuestion}", "/{numQuestion}/"})
    public ResponseEntity<AnswerSubmissionResponse> submitAnswer(
            @PathVariable Long courseId,
            @PathVariable Long quizId,
            @PathVariable Integer numQuestion,
            @RequestBody SubmitAnswerRequest request
    ) {
        return ResponseEntity.ok(quizAttemptService.submitAnswer(courseId, quizId, numQuestion, request));
    }
}
