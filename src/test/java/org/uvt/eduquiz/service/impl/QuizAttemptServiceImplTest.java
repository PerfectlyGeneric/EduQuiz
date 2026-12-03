package org.uvt.eduquiz.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.uvt.eduquiz.config.exception.QuizUnavailableException;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.dto.AnswerSubmissionResponse;
import org.uvt.eduquiz.dto.QuestionView;
import org.uvt.eduquiz.dto.QuizFinalizeResponse;
import org.uvt.eduquiz.dto.SubmitAnswerRequest;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.AttemptAnswer;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.QuizAttempt;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.entity.enums.AttemptStatusEnum;
import org.uvt.eduquiz.entity.enums.DifficultyEnum;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;
import org.uvt.eduquiz.entity.enums.RoleEnum;
import org.uvt.eduquiz.repository.AttemptAnswerRepository;
import org.uvt.eduquiz.repository.QuizAttemptRepository;
import org.uvt.eduquiz.repository.UserRepository;
import org.uvt.eduquiz.service.QuizService;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizAttemptServiceImplTest {

    @Mock
    private QuizService quizService;
    @Mock
    private QuizAttemptRepository quizAttemptRepository;
    @Mock
    private AttemptAnswerRepository attemptAnswerRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QuizAttemptServiceImpl quizAttemptService;

    private Course course;
    private Quiz quiz;
    private Question q1;
    private Question q2;
    private Question q3;
    private User student;
    private QuizAttempt inProgressAttempt;

    @BeforeEach
    void setUp() {
        course = new Course(1L, "Programare Web", "HTTP & Angular");
        quiz = new Quiz(1L, "Quiz 1", "Instructions", 15, true, course, null);

        q1 = new Question(101L, QuestionTypeEnum.SINGLE_CHOICE, "Method to submit?", "POST",
                DifficultyEnum.EASY, 5, "Use POST.", course, null, null);
        q1.addOption(new AnswerOption(1001L, "GET", false, 1, q1));
        q1.addOption(new AnswerOption(1002L, "POST", true, 2, q1));

        q2 = new Question(102L, QuestionTypeEnum.TEXT, "Data format?", "JSON",
                DifficultyEnum.EASY, 5, "Responses are JSON.", course, null, null);

        q3 = new Question(103L, QuestionTypeEnum.SINGLE_CHOICE, "Not found code?", "404 Not Found",
                DifficultyEnum.MEDIUM, 10, "404 means not found.", course, null, null);
        q3.addOption(new AnswerOption(1003L, "200 OK", false, 1, q3));
        q3.addOption(new AnswerOption(1004L, "404 Not Found", true, 2, q3));

        quiz.addQuestion(q1, 1);
        quiz.addQuestion(q2, 2);
        quiz.addQuestion(q3, 3);

        student = new User(7L, "Default Student", "student@eduquiz.local", "hash", RoleEnum.STUDENT, true);
        inProgressAttempt = new QuizAttempt(
                50L,
                new Timestamp(System.currentTimeMillis()),
                null,
                AttemptStatusEnum.IN_PROGRESS,
                null,
                quiz,
                student
        );

        lenient().when(userRepository.findByEmail("student@eduquiz.local")).thenReturn(Optional.of(student));
    }

    @Test
    void getQuestionView_returnsOptionsAndPreviousAnswer() {
        AttemptAnswer saved = new AttemptAnswer(200L, "POST", true, BigDecimal.valueOf(5), inProgressAttempt, q1);
        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);
        when(quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                1L, 7L, AttemptStatusEnum.IN_PROGRESS)).thenReturn(Optional.of(inProgressAttempt));
        when(attemptAnswerRepository.findByAttemptIdAndQuestionId(50L, 101L)).thenReturn(Optional.of(saved));

        QuestionView view = quizAttemptService.getQuestionView(1L, 1L, 1);

        assertEquals(1, view.numQuestion());
        assertEquals(3, view.totalQuestions());
        assertEquals("Method to submit?", view.text());
        assertEquals(5.0, view.points());
        assertEquals(QuestionTypeEnum.SINGLE_CHOICE, view.type());
        assertEquals(List.of("GET", "POST"), view.options());
        assertEquals("POST", view.previousAnswer());
    }

    @Test
    void getQuestionView_returnsNullOptionsForTextQuestion() {
        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);
        when(quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                1L, 7L, AttemptStatusEnum.IN_PROGRESS)).thenReturn(Optional.empty());

        QuestionView view = quizAttemptService.getQuestionView(1L, 1L, 2);

        assertEquals(QuestionTypeEnum.TEXT, view.type());
        assertNull(view.options());
        assertNull(view.previousAnswer());
    }

    @Test
    void getQuestionView_throwsNotFoundWhenIndexInvalid() {
        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);

        assertThrows(ResourceNotFoundException.class, () -> quizAttemptService.getQuestionView(1L, 1L, 4));
        assertThrows(ResourceNotFoundException.class, () -> quizAttemptService.getQuestionView(1L, 1L, 0));
    }

    @Test
    void getQuestionView_propagatesQuizUnavailableException() {
        when(quizService.loadAvailableQuiz(1L, 4L)).thenThrow(new QuizUnavailableException("Quiz 4 is not available"));

        assertThrows(QuizUnavailableException.class, () -> quizAttemptService.getQuestionView(1L, 4L, 1));
    }

    @Test
    void submitAnswer_gradesWrongThenRightAndUpsertsAttemptAnswer() {
        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);
        when(quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                1L, 7L, AttemptStatusEnum.IN_PROGRESS)).thenReturn(Optional.of(inProgressAttempt));

        AttemptAnswer existing = new AttemptAnswer(201L, "GET", false, BigDecimal.ZERO, inProgressAttempt, q1);
        when(attemptAnswerRepository.findByAttemptIdAndQuestionId(50L, 101L))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(attemptAnswerRepository.save(any(AttemptAnswer.class))).thenAnswer(inv -> inv.getArgument(0));

        AnswerSubmissionResponse wrong = quizAttemptService.submitAnswer(1L, 1L, 1, new SubmitAnswerRequest("GET"));
        assertFalse(wrong.correct());
        assertEquals(0.0, wrong.pointsAwarded());
        assertEquals("Use POST.", wrong.explanation());
        assertEquals("Use POST.", wrong.message());

        AnswerSubmissionResponse right = quizAttemptService.submitAnswer(1L, 1L, 1, new SubmitAnswerRequest(" post "));
        assertTrue(right.correct());
        assertEquals(5.0, right.pointsAwarded());
        assertNull(right.explanation());
        assertEquals("POST", existing.getTextAnswer());
        assertEquals(1, existing.getSelectedOptions().size());
    }

    @Test
    void submitAnswer_gradesTextQuestionCaseInsensitively() {
        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);
        when(quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                1L, 7L, AttemptStatusEnum.IN_PROGRESS)).thenReturn(Optional.of(inProgressAttempt));
        when(attemptAnswerRepository.findByAttemptIdAndQuestionId(50L, 102L)).thenReturn(Optional.empty());
        when(attemptAnswerRepository.save(any(AttemptAnswer.class))).thenAnswer(inv -> inv.getArgument(0));

        AnswerSubmissionResponse res = quizAttemptService.submitAnswer(1L, 1L, 2, new SubmitAnswerRequest(" json "));

        assertTrue(res.correct());
        assertEquals(5.0, res.pointsAwarded());
        assertNull(res.explanation());
    }

    @Test
    void finalizeQuiz_computesScoreWithUnansweredQuestionAndMarksSubmitted() {
        AttemptAnswer a1 = new AttemptAnswer(201L, "POST", true, BigDecimal.valueOf(5), inProgressAttempt, q1);
        AttemptAnswer a2 = new AttemptAnswer(202L, "json", true, BigDecimal.valueOf(5), inProgressAttempt, q2);

        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);
        when(quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                1L, 7L, AttemptStatusEnum.IN_PROGRESS)).thenReturn(Optional.of(inProgressAttempt));
        when(attemptAnswerRepository.findByAttemptId(50L)).thenReturn(List.of(a1, a2));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(inv -> inv.getArgument(0));

        QuizFinalizeResponse response = quizAttemptService.finalizeQuiz(1L, 1L);

        assertEquals(1L, response.quizId());
        assertEquals(1L, response.courseId());
        assertEquals("Quiz 1", response.quizTitle());
        assertEquals(10.0, response.finalScore());
        assertEquals(20.0, response.maxScore());
        assertEquals(2, response.answeredCount());
        assertEquals(3, response.totalQuestions());
        assertEquals(3, response.questionResults().size());

        assertNull(response.questionResults().get(2).studentAnswer());
        assertFalse(response.questionResults().get(2).correct());
        assertEquals(0.0, response.questionResults().get(2).pointsAwarded());
        assertEquals(10.0, response.questionResults().get(2).maxPoints());
        assertEquals("404 means not found.", response.questionResults().get(2).explanation());

        assertEquals(AttemptStatusEnum.SUBMITTED, inProgressAttempt.getStatus());
        assertNotNull(inProgressAttempt.getSubmittedAt());
        assertEquals(0, BigDecimal.valueOf(10.0).compareTo(inProgressAttempt.getTotalScore()));
        verify(quizAttemptRepository).save(inProgressAttempt);
    }

    @Test
    void finalizeQuiz_whenNoAttemptStartedYet_createsAndSubmitsWithZeroScore() {
        when(quizService.loadAvailableQuiz(1L, 1L)).thenReturn(quiz);
        when(quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                1L, 7L, AttemptStatusEnum.IN_PROGRESS)).thenReturn(Optional.empty());
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(inv -> {
            QuizAttempt saved = inv.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(99L);
            }
            return saved;
        });
        when(attemptAnswerRepository.findByAttemptId(99L)).thenReturn(List.of());

        QuizFinalizeResponse response = quizAttemptService.finalizeQuiz(1L, 1L);

        assertEquals(0.0, response.finalScore());
        assertEquals(20.0, response.maxScore());
        assertEquals(0, response.answeredCount());
        assertEquals(3, response.totalQuestions());
    }
}
