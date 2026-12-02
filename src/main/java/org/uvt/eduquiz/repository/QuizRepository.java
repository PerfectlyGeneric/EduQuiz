package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.Quiz;

public interface QuizRepository extends CrudRepository<Quiz, Long> {
}
