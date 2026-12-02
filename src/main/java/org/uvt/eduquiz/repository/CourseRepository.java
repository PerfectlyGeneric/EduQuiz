package org.uvt.eduquiz.repository;

import org.springframework.data.repository.CrudRepository;
import org.uvt.eduquiz.entity.Course;

interface CourseRepository extends CrudRepository<Course, Long> {
}
