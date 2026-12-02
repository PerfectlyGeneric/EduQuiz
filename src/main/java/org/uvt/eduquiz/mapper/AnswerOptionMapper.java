package org.uvt.eduquiz.mapper;

import org.uvt.eduquiz.DTO.AnswerOptionDto;
import org.uvt.eduquiz.DTO.CategoryDto;
import org.uvt.eduquiz.DTO.QuestionDto;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.Question;

public class AnswerOptionMapper {
    public static AnswerOptionDto toDto(AnswerOption option) {
        return new AnswerOptionDto(option.getId(),
                option.getText(),
                option.getCorrect(),
                option.getPosition(),
                option.getQuestion().getId()
        );
    }

    public static AnswerOption toEntity(AnswerOptionDto option, Question question) {

        return new AnswerOption(
                option.optionId(),
                option.text(),
                option.correct(),
                option.position(),
                question
        );

    }
}
