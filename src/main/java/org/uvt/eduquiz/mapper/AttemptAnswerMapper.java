package org.uvt.eduquiz.mapper;

import org.uvt.eduquiz.DTO.AnswerOptionDto;
import org.uvt.eduquiz.DTO.AttemptAnswerDto;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.AttemptAnswer;
import org.uvt.eduquiz.entity.Question;

import java.util.List;

public class AttemptAnswerMapper {
    public static AttemptAnswerDto toDto(AttemptAnswer answer) {
        return new AttemptAnswerDto(answer.getId(),
                answer.getTextAnswer(),
                answer.getCorrect(),
                answer.getPointsAwarded(),
                answer.getAttempt().getId(),
                answer.getQuestion().getId(),
                answer.getSelectedOptions().stream().map(AnswerOptionMapper::toDto).toList()
        );
    }

    public static AttemptAnswer toEntity(AnswerOptionDto option, List<AnswerOption> answerOptions) {

        return new AttemptAnswer(
                option.optionId(),
                option.text(),
                option.correct(),
                option.position(),
                question
        );

    }
}
