package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.QuizQuestion;

interface QuizQuestionRepository extends CrudRepository<QuizQuestion, Long> {
}
