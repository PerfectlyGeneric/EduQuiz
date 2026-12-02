package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.QuizQuestion;

public interface QuizQuestionRepository extends CrudRepository<QuizQuestion, Long> {
}
