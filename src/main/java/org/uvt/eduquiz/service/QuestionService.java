package org.uvt.eduquiz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.uvt.eduquiz.dto.QuestionDto;

import java.util.List;

public interface QuestionService {

    List<QuestionDto> findAll();

    Page<QuestionDto> findAll(Pageable pageable);

    List<QuestionDto> findByCourseId(Long courseId);

    List<QuestionDto> findByCategoryId(Long categoryId);

    QuestionDto findById(Long id);

    QuestionDto create(QuestionDto questionDto);

    QuestionDto update(Long id, QuestionDto questionDto);

    void delete(Long id);
}
