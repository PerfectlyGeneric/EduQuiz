package org.uvt.eduquiz.controller;

import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uvt.eduquiz.DTO.CourseDto;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.mapper.CourseMapper;
import org.uvt.eduquiz.repository.CourseRepository;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository){
        this.courseRepository = courseRepository;
    }
    @PostMapping
    public ResponseEntity<Integer> add_course(@RequestBody @NotNull CourseDto courseDto){
        Course c = CourseMapper.toEntity(courseDto);
        return ResponseEntity.ok(courseRepository.save(c).getId());
    }
    @DeleteMapping
    public ResponseEntity<> removeCourse(@RequestBody @NotNull Long courseId){

        if(!)

    }
}
