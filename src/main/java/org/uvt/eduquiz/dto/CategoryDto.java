package org.uvt.eduquiz.dto;

public record CategoryDto(
        Long id,
        String name,
        Long courseId
) { }
