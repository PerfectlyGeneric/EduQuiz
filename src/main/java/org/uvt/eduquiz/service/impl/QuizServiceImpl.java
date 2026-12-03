package org.uvt.eduquiz.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.uvt.eduquiz.config.exception.QuizUnavailableException;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.dto.QuizOverview;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.QuizQuestion;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.mapper.QuizMapper;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.repository.QuestionRepository;
import org.uvt.eduquiz.repository.QuizRepository;
import org.uvt.eduquiz.repository.UserRepository;
import org.uvt.eduquiz.service.QuizService;

import java.util.List;

@Service
@Transactional
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final QuizMapper quizMapper;

    public QuizServiceImpl(QuizRepository quizRepository, QuestionRepository questionRepository, CourseRepository courseRepository, UserRepository userRepository, QuizMapper quizMapper) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.quizMapper = quizMapper;
    }

    @Override
    public List<QuizDto> findAll() {
        return quizRepository.findAll().stream().map(quizMapper::toDto).toList();
    }

    @Override
    public Page<QuizDto> findAll(Pageable pageable) {
        return quizRepository.findAll(pageable).map(quizMapper::toDto);
    }

    @Override
    public List<QuizDto> findByCourseId(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course " + courseId + " not found");
        }
        return quizRepository.findByCourseId(courseId).stream().map(quizMapper::toDto).toList();
    }

    @Override
    public QuizDto findById(Long id) {
        return quizMapper.toDto(findEntityById(id));
    }

    @Override
    public QuizOverview getQuizOverview(Long courseId, Long quizId) {
        Quiz quiz = loadAvailableQuiz(courseId, quizId);
        List<Integer> questionPoints = quiz.getQuizQuestions().stream()
                .map(qq -> qq.getQuestion().getPoints())
                .toList();
        int totalPoints = questionPoints.stream().mapToInt(Integer::intValue).sum();

        return new QuizOverview(
                quiz.getId(),
                quiz.getCourse().getId(),
                quiz.getTitle(),
                quiz.getInstructions(),
                quiz.getTimeLimitMin(),
                questionPoints.size(),
                totalPoints,
                questionPoints
        );
    }

    @Override
    public Quiz loadAvailableQuiz(Long courseId, Long quizId) {
        Quiz quiz = quizRepository.findQuizByIdAndCourseId(quizId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Quiz " + quizId + " not found in course " + courseId));
        if (!Boolean.TRUE.equals(quiz.getAvailable())) {
            throw new QuizUnavailableException("Quiz " + quizId + " is not available");
        }
        return quiz;
    }

    @Override
    public QuizDto create(QuizDto dto) {
        Course course = resolveCourse(dto.courseId());
        User createdBy = resolveUser(dto.createdById());

        Quiz quiz = quizMapper.toEntity(dto, course, createdBy);
        quiz.setId(null);

        return quizMapper.toDto(quizRepository.save(quiz));
    }

    @Override
    public QuizDto update(Long id, QuizDto dto) {
        Quiz existing = findEntityById(id);
        existing.setTitle(dto.title());
        existing.setInstructions(dto.instructions());
        existing.setTimeLimitMin(dto.timeLimitMin());
        if (dto.available() != null) {
            existing.setAvailable(dto.available());
        }
        if (dto.courseId() != null) {
            existing.setCourse(resolveCourse(dto.courseId()));
        }
        return quizMapper.toDto(quizRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        Quiz existing = findEntityById(id);
        quizRepository.delete(existing);
    }

    @Override
    public QuizDto addQuestion(Long quizId, Long questionId, Integer position) {
        Quiz quiz = findEntityById(quizId);
        Question question = questionRepository.findById(questionId).orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + questionId));

        int targetPosition = (position != null) ? position : quiz.getQuizQuestions().size() + 1;

        for (QuizQuestion existingLink : quiz.getQuizQuestions()) {
            if (existingLink.getQuestion().getId().equals(questionId)) {
                existingLink.setPosition(targetPosition);
                return quizMapper.toDto(quizRepository.save(quiz));
            }
        }

        quiz.addQuestion(question, targetPosition);
        return quizMapper.toDto(quizRepository.save(quiz));
    }

    @Override
    public QuizDto removeQuestion(Long quizId, Long questionId) {
        Quiz quiz = findEntityById(quizId);
        boolean removed = quiz.getQuizQuestions().removeIf(qq -> qq.getQuestion() != null && questionId.equals(qq.getQuestion().getId()));

        if (!removed) {
            throw new ResourceNotFoundException("Question with id " + questionId + " is not in quiz with id: " + quizId);}
        return quizMapper.toDto(quizRepository.save(quiz));
    }

    private Quiz findEntityById(Long id) {
        return quizRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));
    }

    private Course resolveCourse(Long courseId) {
        if (courseId == null) {
            throw new ResourceNotFoundException("Course id is required");
        }
        return courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    private User resolveUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
