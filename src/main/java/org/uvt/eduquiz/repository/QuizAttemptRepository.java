package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.QuizAttempt;

public interface QuizAttemptRepository extends CrudRepository<QuizAttempt, Long> {
}
