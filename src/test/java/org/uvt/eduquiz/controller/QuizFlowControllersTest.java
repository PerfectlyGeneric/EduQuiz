package org.uvt.eduquiz.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.uvt.eduquiz.config.GlobalExceptionHandler;
import org.uvt.eduquiz.config.exception.QuizUnavailableException;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.dto.AnswerSubmissionResponse;
import org.uvt.eduquiz.dto.QuestionResultItem;
import org.uvt.eduquiz.dto.QuestionView;
import org.uvt.eduquiz.dto.QuizDto;
import org.uvt.eduquiz.dto.QuizFinalizeResponse;
import org.uvt.eduquiz.dto.QuizOverview;
import org.uvt.eduquiz.dto.SubmitAnswerRequest;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.service.QuizAttemptService;
import org.uvt.eduquiz.service.QuizService;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class QuizFlowControllersTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private QuizService quizService;
    @Mock
    private QuizAttemptService quizAttemptService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CourseController courseController = new CourseController(courseRepository, quizService);
        QuizController quizController = new QuizController(quizService, quizAttemptService);
        QuestionsController questionsController = new QuestionsController(quizAttemptService);

        mockMvc = MockMvcBuilders.standaloneSetup(courseController, quizController, questionsController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getCourses_returnsCourseList() throws Exception {
        when(courseRepository.findAll()).thenReturn(List.of(
                new Course(1L, "Programare Web", "HTTP & Angular")
        ));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Programare Web"))
                .andExpect(jsonPath("$[0].description").value("HTTP & Angular"));
    }

    @Test
    void getCourseQuizzes_matchesTrailingSlashAndReturnsQuizzes() throws Exception {
        when(quizService.findByCourseId(1L)).thenReturn(List.of(
                new QuizDto(1L, "Quiz 1", "Instructions", 15, true, 1L, null)
        ));

        mockMvc.perform(get("/api/courses/1/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].courseId").value(1))
                .andExpect(jsonPath("$[0].title").value("Quiz 1"))
                .andExpect(jsonPath("$[0].timeLimitMin").value(15))
                .andExpect(jsonPath("$[0].available").value(true));
    }

    @Test
    void getQuizOverview_returnsTimeLimitMinAndQuestionPoints() throws Exception {
        when(quizService.getQuizOverview(1L, 1L)).thenReturn(
                new QuizOverview(1L, 1L, "Quiz 1", "Instr", 15, 3, 20, List.of(5, 5, 10))
        );

        mockMvc.perform(get("/api/courses/1/quizes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.courseId").value(1))
                .andExpect(jsonPath("$.timeLimitMin").value(15))
                .andExpect(jsonPath("$.totalQuestions").value(3))
                .andExpect(jsonPath("$.totalPoints").value(20))
                .andExpect(jsonPath("$.questionPoints[2]").value(10));
    }

    @Test
    void getQuizOverview_returnsForbiddenWithMessageWhenUnavailable() throws Exception {
        when(quizService.getQuizOverview(3L, 4L))
                .thenThrow(new QuizUnavailableException("Quiz 4 is not available"));

        mockMvc.perform(get("/api/courses/3/quizes/4"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Quiz 4 is not available"));
    }

    @Test
    void getQuestion_returnsQuestionView() throws Exception {
        when(quizAttemptService.getQuestionView(1L, 1L, 1)).thenReturn(
                new QuestionView(1, 3, "Which method?", 5.0, QuestionTypeEnum.SINGLE_CHOICE,
                        List.of("GET", "POST"), "GET")
        );

        mockMvc.perform(get("/api/courses/1/quizes/1/questions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numQuestion").value(1))
                .andExpect(jsonPath("$.totalQuestions").value(3))
                .andExpect(jsonPath("$.text").value("Which method?"))
                .andExpect(jsonPath("$.points").value(5.0))
                .andExpect(jsonPath("$.type").value("SINGLE_CHOICE"))
                .andExpect(jsonPath("$.options[1]").value("POST"))
                .andExpect(jsonPath("$.previousAnswer").value("GET"));
    }

    @Test
    void submitAnswer_deserializesAnswerAndReturnsResponse() throws Exception {
        when(quizAttemptService.submitAnswer(eq(1L), eq(1L), eq(1), eq(new SubmitAnswerRequest("POST"))))
                .thenReturn(new AnswerSubmissionResponse(true, "Correct answer!", null, 5.0));

        mockMvc.perform(post("/api/courses/1/quizes/1/questions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answer\":\"POST\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.message").value("Correct answer!"))
                .andExpect(jsonPath("$.pointsAwarded").value(5.0));
    }

    @Test
    void finalizeQuiz_returnsQuizFinalizeResponse() throws Exception {
        when(quizAttemptService.finalizeQuiz(1L, 1L)).thenReturn(
                new QuizFinalizeResponse(
                        1L, 1L, "Quiz 1", 10.0, 20.0, 2, 3,
                        List.of(
                                new QuestionResultItem(1, "Q1", "POST", true, 5.0, 5.0, null),
                                new QuestionResultItem(2, "Q2", "json", true, 5.0, 5.0, null),
                                new QuestionResultItem(3, "Q3", null, false, 0.0, 10.0, "Exp 3")
                        )
                )
        );

        mockMvc.perform(post("/api/courses/1/quizes/1/finalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quizId").value(1))
                .andExpect(jsonPath("$.courseId").value(1))
                .andExpect(jsonPath("$.quizTitle").value("Quiz 1"))
                .andExpect(jsonPath("$.finalScore").value(10.0))
                .andExpect(jsonPath("$.maxScore").value(20.0))
                .andExpect(jsonPath("$.answeredCount").value(2))
                .andExpect(jsonPath("$.totalQuestions").value(3))
                .andExpect(jsonPath("$.questionResults[2].explanation").value("Exp 3"));
    }

    @Test
    void getCourseQuizzes_returnsNotFoundWithMessageWhenCourseMissing() throws Exception {
        when(quizService.findByCourseId(999L))
                .thenThrow(new ResourceNotFoundException("Course 999 not found"));

        mockMvc.perform(get("/api/courses/999/"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course 999 not found"));
    }
}
