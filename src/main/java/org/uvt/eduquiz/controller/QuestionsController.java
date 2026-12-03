package org.uvt.eduquiz.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.uvt.eduquiz.dto.QuestionView;

@RestController
@RequestMapping("/api/courses/{courseId}/quizes/{quizId}/questions")
class QuestionsController {

    @GetMapping("/{questionId}")
    public ResponseEntity<QuestionView> getQuestionOverview(@PathVariable Long questionId){

    }
}
