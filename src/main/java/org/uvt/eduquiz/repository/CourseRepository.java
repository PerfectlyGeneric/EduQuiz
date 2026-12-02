package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.Course;

public interface CourseRepository extends CrudRepository<Course, Long> {
}
