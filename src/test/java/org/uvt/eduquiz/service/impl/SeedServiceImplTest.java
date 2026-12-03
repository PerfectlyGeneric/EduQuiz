package org.uvt.eduquiz.service.impl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.uvt.eduquiz.dto.SeedResponse;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.entity.enums.RoleEnum;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.repository.QuestionRepository;
import org.uvt.eduquiz.repository.QuizRepository;
import org.uvt.eduquiz.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeedServiceImplTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private QuizRepository quizRepository;
    @Mock
    private UserRepository userRepository;

    private SeedServiceImpl seedService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        seedService = new SeedServiceImpl(
                courseRepository,
                questionRepository,
                quizRepository,
                userRepository,
                objectMapper
        );

        User professor = new User(1L, "Demo Professor", "professor@eduquiz.local", "hash", RoleEnum.PROFESSOR, true);
        lenient().when(userRepository.findByEmail("professor@eduquiz.local")).thenReturn(Optional.of(professor));
        lenient().when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(questionRepository.save(any(Question.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void seedSampleData_insertsCoursesQuizzesQuestionsAndCorrectOptions() {
        when(courseRepository.existsByTitle(anyString())).thenReturn(false);

        SeedResponse response = seedService.seedSampleData();

        assertTrue(response.seeded());
        assertEquals(3, response.coursesCreated());
        assertEquals(4, response.quizzesCreated());
        assertEquals(8, response.questionsCreated());

        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
        verify(questionRepository, times(8)).save(questionCaptor.capture());

        Question firstQuestion = questionCaptor.getAllValues().get(0);
        assertEquals(4, firstQuestion.getOptions().size());
        List<AnswerOption> correctOptions = firstQuestion.getOptions().stream()
                .filter(AnswerOption::getCorrect)
                .toList();
        assertEquals(1, correctOptions.size());
        assertEquals("POST", correctOptions.get(0).getText());
        assertEquals(2, correctOptions.get(0).getPosition());
    }

    @Test
    void seedSampleData_isIdempotentWhenCoursesAlreadyExist() {
        when(courseRepository.existsByTitle(anyString())).thenReturn(true);

        SeedResponse response = seedService.seedSampleData();

        assertFalse(response.seeded());
        assertEquals(0, response.coursesCreated());
        assertEquals(0, response.quizzesCreated());
        assertEquals(0, response.questionsCreated());

        verify(courseRepository, never()).save(any());
        verify(questionRepository, never()).save(any());
        verify(quizRepository, never()).save(any());
    }
}
