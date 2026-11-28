package org.uvt.eduquiz.mapper;

import org.springframework.stereotype.Component;
import org.uvt.eduquiz.DTO.CategoryDto;
import org.uvt.eduquiz.entity.Category;
import org.uvt.eduquiz.entity.Course;

@Component
public class CategoryMapper {

    public CategoryDto toDto(Category category) {
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getCourse().getId()
        );
    }

    public Category toEntity(CategoryDto categoryDto, Course course) {

        Category category = new Category();
        category.setId(categoryDto.id());
        category.setName(categoryDto.name());
        category.setCourse(course);
        return category;

    }
}
