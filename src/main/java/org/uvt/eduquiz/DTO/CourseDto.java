package org.uvt.eduquiz.DTO;

import org.uvt.eduquiz.entity.Category;

import java.util.List;

public record CourseDto(
        Long courseId,
        String title,
        String description,
        List<UserDto> user,
        List<CategoryDto> categories,
        List<QuestionDto> questions,
        List<QuizDto> quizzes
) {
}
