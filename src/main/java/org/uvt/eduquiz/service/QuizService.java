package org.uvt.eduquiz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.dto.QuizOverview;
import org.uvt.eduquiz.entity.Quiz;

import java.util.List;

public interface QuizService {

    List<QuizDto> findAll();

    Page<QuizDto> findAll(Pageable pageable);

    List<QuizDto> findByCourseId(Long courseId);

    QuizDto findById(Long id);

    QuizOverview getQuizOverview(Long courseId, Long quizId);

    Quiz loadAvailableQuiz(Long courseId, Long quizId);

    QuizDto create(QuizDto quizDto);

    QuizDto update(Long id, QuizDto quizDto);

    void delete(Long id);

    QuizDto addQuestion(Long quizId, Long questionId, Integer position);

    QuizDto removeQuestion(Long quizId, Long questionId);
}
