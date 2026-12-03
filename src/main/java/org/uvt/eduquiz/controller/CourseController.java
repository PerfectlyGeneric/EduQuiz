package org.uvt.eduquiz.controller;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.uvt.eduquiz.dto.CourseDto;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.mapper.CourseMapper;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.service.QuizService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
class CourseController {

    private final CourseRepository courseRepository;
    private final QuizService quizService;

    CourseController(CourseRepository courseRepository, QuizService quizService) {
        this.courseRepository = courseRepository;
        this.quizService = quizService;
    }


    @GetMapping
    public ResponseEntity<List<CourseDto>> getCourses(){
        List<CourseDto> courseDtos = new ArrayList<>();
        courseRepository.findAll().forEach(course -> courseDtos.add(CourseMapper.toDto(course)));
        return ResponseEntity.ok(courseDtos);
    }

    @GetMapping({"/{courseId}", "/{courseId}/"})
    public ResponseEntity<List<QuizDto>> getQuizesForCourseId(@PathVariable @NotNull Long courseId){
        return ResponseEntity.ok(quizService.findByCourseId(courseId));
    }
}
