package org.uvt.eduquiz.mapper;

import org.springframework.stereotype.Component;
import org.uvt.eduquiz.dto.AnswerOptionDto;
import org.uvt.eduquiz.dto.QuestionDto;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.Category;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.User;

import java.util.List;

@Component
public class QuestionMapper {

    public QuestionDto toDto(Question question) {
        List<AnswerOptionDto> options = question.getOptions().stream().map(this::toOptionDto).toList();

        return new QuestionDto(
                question.getId(),
                question.getType(),
                question.getText(),
                question.getRightAnswer(),
                question.getDifficulty(),
                question.getPoints(),
                question.getExplanation(),
                question.getCourse() != null ? question.getCourse().getId() : null,
                question.getCategory() != null ? question.getCategory().getId() : null,
                question.getCreatedBy() != null ? question.getCreatedBy().getId() : null,
                options
        );
    }

    public Question toEntity(QuestionDto dto, Course course, Category category, User createdBy) {
        Question question = new Question();
        question.setId(dto.id());
        if (dto.type() != null) {
            question.setType(dto.type());
        }
        question.setText(dto.text());
        question.setRightAnswer(dto.rightAnswer());
        if (dto.difficulty() != null) {
            question.setDifficulty(dto.difficulty());
        }
        if (dto.points() != null) {
            question.setPoints(dto.points());
        }
        question.setExplanation(dto.explanation());
        question.setCourse(course);
        question.setCategory(category);
        question.setCreatedBy(createdBy);

        if (dto.options() != null) {
            for (AnswerOptionDto optionDto : dto.options()) {
                question.addOption(toOptionEntity(optionDto));
            }
        }

        return question;
    }

    public AnswerOptionDto toOptionDto(AnswerOption option) {
        return new AnswerOptionDto(
                option.getId(),
                option.getText(),
                option.getCorrect(),
                option.getPosition()
        );
    }

    public AnswerOption toOptionEntity(AnswerOptionDto dto) {
        AnswerOption option = new AnswerOption();
        option.setId(dto.id());
        option.setText(dto.text());
        option.setCorrect(dto.correct() != null ? dto.correct() : false);
        option.setPosition(dto.position());
        return option;
    }
}
