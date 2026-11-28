package org.uvt.eduquiz.DTO;

public record CategoryDto(
        Long id,
        String name,
        Long courseId
) { }
