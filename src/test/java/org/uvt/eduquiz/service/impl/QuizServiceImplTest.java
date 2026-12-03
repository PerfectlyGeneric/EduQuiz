package org.uvt.eduquiz.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.uvt.eduquiz.config.exception.QuizUnavailableException;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.dto.QuizOverview;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.enums.DifficultyEnum;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;
import org.uvt.eduquiz.mapper.QuizMapper;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.repository.QuestionRepository;
import org.uvt.eduquiz.repository.QuizRepository;
import org.uvt.eduquiz.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

    @Mock
    private QuizRepository quizRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private QuizMapper quizMapper;

    @InjectMocks
    private QuizServiceImpl quizService;

    @Test
    void findByCourseId_returnsQuizzesWhenCourseExists() {
        Course course = new Course(1L, "Web", "Desc");
        Quiz quiz = new Quiz(10L, "Quiz 1", "Instr", 15, true, course, null);
        QuizDto dto = new QuizDto(10L, "Quiz 1", "Instr", 15, true, 1L, null);

        when(courseRepository.existsById(1L)).thenReturn(true);
        when(quizRepository.findByCourseId(1L)).thenReturn(List.of(quiz));
        when(quizMapper.toDto(quiz)).thenReturn(dto);

        List<QuizDto> result = quizService.findByCourseId(1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).id());
    }

    @Test
    void findByCourseId_throwsNotFoundWhenCourseMissing() {
        when(courseRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> quizService.findByCourseId(99L));
    }

    @Test
    void getQuizOverview_returnsOverviewForAvailableQuiz() {
        Course course = new Course(1L, "Web", "Desc");
        Quiz quiz = new Quiz(1L, "HTTP Quiz", "Answer all", 15, true, course, null);
        Question q1 = new Question(101L, QuestionTypeEnum.SINGLE_CHOICE, "Q1", "POST",
                DifficultyEnum.EASY, 5, "Exp 1", course, null, null);
        Question q2 = new Question(102L, QuestionTypeEnum.TEXT, "Q2", "JSON",
                DifficultyEnum.MEDIUM, 10, "Exp 2", course, null, null);
        quiz.addQuestion(q1, 1);
        quiz.addQuestion(q2, 2);

        when(quizRepository.findQuizByIdAndCourseId(1L, 1L)).thenReturn(Optional.of(quiz));

        QuizOverview overview = quizService.getQuizOverview(1L, 1L);

        assertEquals(1L, overview.id());
        assertEquals(1L, overview.courseId());
        assertEquals("HTTP Quiz", overview.title());
        assertEquals(15, overview.timeLimitMin());
        assertEquals(2, overview.totalQuestions());
        assertEquals(15, overview.totalPoints());
        assertEquals(List.of(5, 10), overview.questionPoints());
    }

    @Test
    void getQuizOverview_throwsUnavailableWhenQuizIsNotAvailable() {
        Course course = new Course(1L, "Web", "Desc");
        Quiz quiz = new Quiz(4L, "Draft Quiz", "Not ready", null, false, course, null);

        when(quizRepository.findQuizByIdAndCourseId(4L, 1L)).thenReturn(Optional.of(quiz));

        assertThrows(QuizUnavailableException.class, () -> quizService.getQuizOverview(1L, 4L));
    }

    @Test
    void getQuizOverview_throwsNotFoundWhenQuizMissing() {
        when(quizRepository.findQuizByIdAndCourseId(404L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> quizService.getQuizOverview(1L, 404L));
    }
}
