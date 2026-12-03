package org.uvt.eduquiz.mapper;

import org.uvt.eduquiz.dto.CategoryDto;
import org.uvt.eduquiz.dto.CourseDto;
import org.uvt.eduquiz.entity.Category;
import org.uvt.eduquiz.entity.Course;

public class CourseMapper {
    public static CourseDto toDto(Course course) {
        return new CourseDto(
                course.getId(),
                course.getTitle(),
                course.getDescription()
        );
    }

    public static Course toEntity(CourseDto courseDto) {
        return new Course(courseDto.id(), courseDto.title(), courseDto.description());

    }
}
