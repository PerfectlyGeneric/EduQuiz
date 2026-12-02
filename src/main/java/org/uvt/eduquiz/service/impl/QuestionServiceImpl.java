package org.uvt.eduquiz.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.uvt.eduquiz.dto.AnswerOptionDto;
import org.uvt.eduquiz.dto.QuestionDto;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.Category;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.mapper.QuestionMapper;
import org.uvt.eduquiz.repository.CategoryRepository;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.repository.QuestionRepository;
import org.uvt.eduquiz.repository.UserRepository;
import org.uvt.eduquiz.service.QuestionService;

import java.util.List;

@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final QuestionMapper questionMapper;

    public QuestionServiceImpl(QuestionRepository questionRepository, CourseRepository courseRepository, CategoryRepository categoryRepository, UserRepository userRepository, QuestionMapper questionMapper) {
        this.questionRepository = questionRepository;
        this.courseRepository = courseRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.questionMapper = questionMapper;
    }

    @Override
    public List<QuestionDto> findAll() {
        return questionRepository.findAll().stream().map(questionMapper::toDto).toList();
    }

    @Override
    public Page<QuestionDto> findAll(Pageable pageable) {
        return questionRepository.findAll(pageable).map(questionMapper::toDto);
    }

    @Override
    public List<QuestionDto> findByCourseId(Long courseId) {
        return questionRepository.findByCourseId(courseId).stream().map(questionMapper::toDto).toList();
    }

    @Override
    public List<QuestionDto> findByCategoryId(Long categoryId) {
        return questionRepository.findByCategoryId(categoryId).stream().map(questionMapper::toDto).toList();
    }

    @Override
    public QuestionDto findById(Long id) {
        return questionMapper.toDto(findEntityById(id));
    }

    @Override
    public QuestionDto create(QuestionDto dto) {
        Course course = resolveCourse(dto.courseId());
        Category category = resolveCategory(dto.categoryId());
        User createdBy = resolveUser(dto.createdById());

        Question question = questionMapper.toEntity(dto, course, category, createdBy);
        question.setId(null);
        for (AnswerOption option : question.getOptions()) {
            option.setId(null);
        }

        return questionMapper.toDto(questionRepository.save(question));
    }

    @Override
    public QuestionDto update(Long id, QuestionDto dto) {
        Question existing = findEntityById(id);
        if (dto.type() != null) {
            existing.setType(dto.type());
        }
        existing.setText(dto.text());
        existing.setRightAnswer(dto.rightAnswer());
        if (dto.difficulty() != null) {
            existing.setDifficulty(dto.difficulty());
        }
        if (dto.points() != null) {
            existing.setPoints(dto.points());
        }
        existing.setExplanation(dto.explanation());

        if (dto.courseId() != null) {
            existing.setCourse(resolveCourse(dto.courseId()));
        }
        existing.setCategory(resolveCategory(dto.categoryId()));

        if (dto.options() != null) {
            existing.getOptions().clear();
            for (AnswerOptionDto optionDto : dto.options()) {
                AnswerOption option = questionMapper.toOptionEntity(optionDto);
                option.setId(null);
                existing.addOption(option);
            }
        }

        return questionMapper.toDto(questionRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        Question existing = findEntityById(id);
        questionRepository.delete(existing);
    }

    private Question findEntityById(Long id) {
        return questionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));
    }

    private Course resolveCourse(Long courseId) {
        if (courseId == null) {
            throw new ResourceNotFoundException("Course id is required");
        }
        return courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private User resolveUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
