package org.uvt.eduquiz.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.uvt.eduquiz.config.exception.DuplicateResourcesException;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.dto.QuestionDto;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.dto.QuizOverview;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.mapper.QuizMapper;
import org.uvt.eduquiz.service.QuestionService;
import org.uvt.eduquiz.service.QuizService;
import org.uvt.eduquiz.repository.QuizRepository;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/quizes")
public class QuizController {
    private final QuizService quizService;
    private final QuestionService questionService;
    private final QuizRepository quizRepository;
    public QuizController(QuizService quizService, QuestionService questionService, QuizRepository quizRepository) {
        this.quizService = quizService;
        this.questionService = questionService;
        this.quizRepository = quizRepository;
    }

    @GetMapping("/{quizId}")
    public ResponseEntity<QuizOverview> getQuestionsForQuiz(@PathVariable Long courseId, @PathVariable Long quizId){

        var quiz = quizRepository.findQuizByIdAndCourseId(quizId,courseId);
        if(quiz.isEmpty()) throw new ResourceNotFoundException("Quiz not found");
        var actualQuiz = quiz.get();
        int sum = 0;
        for(var q: actualQuiz.getQuizQuestions()){
            sum+=q.getQuestion().getPoints();
        }
        return ResponseEntity.ok(
                new QuizOverview(
                        actualQuiz.getId(),
                        actualQuiz.getCourse().getId(),
                        actualQuiz.getTitle(),
                        actualQuiz.getInstructions(),
                        actualQuiz.getTimeLimitMin(),
                        actualQuiz.getQuizQuestions().size(),
                        sum,
                        actualQuiz.getQuizQuestions().stream().map(quizQuestion -> {
                            return quizQuestion.getQuestion().getPoints();
                        }).toList()
                        )

                );

    }
}
