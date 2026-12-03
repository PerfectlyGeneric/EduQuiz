package org.uvt.eduquiz.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.uvt.eduquiz.dto.QuizFinalizeResponse;
import org.uvt.eduquiz.dto.QuizOverview;
import org.uvt.eduquiz.service.QuizAttemptService;
import org.uvt.eduquiz.service.QuizService;

@RestController
@RequestMapping("/api/courses/{courseId}/quizes")
public class QuizController {

    private final QuizService quizService;
    private final QuizAttemptService quizAttemptService;

    public QuizController(QuizService quizService, QuizAttemptService quizAttemptService) {
        this.quizService = quizService;
        this.quizAttemptService = quizAttemptService;
    }

    @GetMapping({"/{quizId}", "/{quizId}/"})
    public ResponseEntity<QuizOverview> getQuizOverview(
            @PathVariable Long courseId,
            @PathVariable Long quizId
    ) {
        return ResponseEntity.ok(quizService.getQuizOverview(courseId, quizId));
    }

    @PostMapping({"/{quizId}/finalize", "/{quizId}/finalize/"})
    public ResponseEntity<QuizFinalizeResponse> finalizeQuiz(
            @PathVariable Long courseId,
            @PathVariable Long quizId
    ) {
        return ResponseEntity.ok(quizAttemptService.finalizeQuiz(courseId, quizId));
    }
}
