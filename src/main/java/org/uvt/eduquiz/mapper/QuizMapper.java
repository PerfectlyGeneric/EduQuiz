package org.uvt.eduquiz.mapper;

import org.springframework.stereotype.Component;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.dto.QuizQuestionDto;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.QuizQuestion;
import org.uvt.eduquiz.entity.User;

import java.util.List;

@Component
public class QuizMapper {

    public QuizDto toDto(Quiz quiz) {
        List<QuizQuestionDto> questions = quiz.getQuizQuestions().stream().map(this::toQuizQuestionDto).toList();

        return new QuizDto(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getInstructions(),
                quiz.getTimeLimitMin(),
                quiz.getAvailable(),
                quiz.getCourse() != null ? quiz.getCourse().getId() : null,
                quiz.getCreatedBy() != null ? quiz.getCreatedBy().getId() : null,
                questions
        );
    }

    public Quiz toEntity(QuizDto dto, Course course, User createdBy) {
        Quiz quiz = new Quiz();
        quiz.setId(dto.id());
        quiz.setTitle(dto.title());
        quiz.setInstructions(dto.instructions());
        quiz.setTimeLimitMin(dto.timeLimitMin());
        quiz.setAvailable(dto.available() != null ? dto.available() : false);
        quiz.setCourse(course);
        quiz.setCreatedBy(createdBy);
        return quiz;
    }

    private QuizQuestionDto toQuizQuestionDto(QuizQuestion quizQuestion) {
        return new QuizQuestionDto(
                quizQuestion.getQuestion() != null ? quizQuestion.getQuestion().getId() : null,
                quizQuestion.getPosition()
        );
    }
}
