package org.uvt.eduquiz.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.uvt.eduquiz.dto.SeedResponse;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.Course;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.entity.enums.DifficultyEnum;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;
import org.uvt.eduquiz.entity.enums.RoleEnum;
import org.uvt.eduquiz.repository.CourseRepository;
import org.uvt.eduquiz.repository.QuestionRepository;
import org.uvt.eduquiz.repository.QuizRepository;
import org.uvt.eduquiz.repository.UserRepository;
import org.uvt.eduquiz.service.SeedService;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeedServiceImpl implements SeedService {

    private static final String SEED_RESOURCE_PATH = "seed/mock-data.json";
    private static final String DEFAULT_PROFESSOR_EMAIL = "professor@eduquiz.local";

    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public SeedServiceImpl(
            CourseRepository courseRepository,
            QuestionRepository questionRepository,
            QuizRepository quizRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper
    ) {
        this.courseRepository = courseRepository;
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public SeedResponse seedSampleData() {
        SeedData seedData = loadSeedData();
        List<SeedCourse> courses = seedData.courses() != null ? seedData.courses() : List.of();
        List<SeedQuiz> quizzes = seedData.quizzes() != null ? seedData.quizzes() : List.of();

        Map<Long, List<SeedQuiz>> quizzesByMockCourseId = quizzes.stream()
                .filter(q -> q.courseId() != null)
                .collect(Collectors.groupingBy(SeedQuiz::courseId));

        User professor = null;
        int coursesCreated = 0;
        int quizzesCreated = 0;
        int questionsCreated = 0;

        for (SeedCourse seedCourse : courses) {
            if (courseRepository.existsByTitle(seedCourse.title())) {
                continue;
            }
            if (professor == null) {
                professor = resolveSeedProfessor();
            }

            Course savedCourse = courseRepository.save(
                    new Course(null, seedCourse.title(), seedCourse.description())
            );
            coursesCreated++;

            List<SeedQuiz> courseQuizzes = quizzesByMockCourseId.getOrDefault(seedCourse.id(), List.of());
            for (SeedQuiz seedQuiz : courseQuizzes) {
                Quiz quiz = new Quiz(
                        null,
                        seedQuiz.title(),
                        seedQuiz.instructions(),
                        seedQuiz.timeLimitMin(),
                        Boolean.TRUE.equals(seedQuiz.available()),
                        savedCourse,
                        professor
                );

                List<SeedQuestion> seedQuestions = seedQuiz.questions() != null ? seedQuiz.questions() : List.of();
                for (SeedQuestion seedQuestion : seedQuestions) {
                    Question question = buildQuestion(seedQuestion, savedCourse, professor);
                    Question savedQuestion = questionRepository.save(question);
                    questionsCreated++;

                    int position = seedQuestion.numQuestion() != null
                            ? seedQuestion.numQuestion()
                            : quiz.getQuizQuestions().size() + 1;
                    quiz.addQuestion(savedQuestion, position);
                }

                quizRepository.save(quiz);
                quizzesCreated++;
            }
        }

        boolean seeded = coursesCreated > 0;
        String message = seeded
                ? "Sample data seeded successfully."
                : "Database already contains the sample courses; no new records created.";

        return new SeedResponse(seeded, message, coursesCreated, quizzesCreated, questionsCreated);
    }

    private Question buildQuestion(SeedQuestion seedQuestion, Course course, User professor) {
        Question question = new Question(
                null,
                seedQuestion.type() != null ? seedQuestion.type() : QuestionTypeEnum.TEXT,
                seedQuestion.text(),
                seedQuestion.rightAnswer(),
                DifficultyEnum.MEDIUM,
                seedQuestion.points() != null ? seedQuestion.points() : 1,
                seedQuestion.explanation(),
                course,
                null,
                professor
        );

        if (seedQuestion.options() != null) {
            List<String> options = seedQuestion.options();
            for (int i = 0; i < options.size(); i++) {
                String optionText = options.get(i);
                boolean isCorrect = seedQuestion.rightAnswer() != null
                        && optionText != null
                        && optionText.trim().equalsIgnoreCase(seedQuestion.rightAnswer().trim());
                question.addOption(new AnswerOption(null, optionText, isCorrect, i + 1, question));
            }
        }
        return question;
    }

    private User resolveSeedProfessor() {
        return userRepository.findByEmail(DEFAULT_PROFESSOR_EMAIL)
                .or(() -> userRepository.findFirstByRoleOrderByIdAsc(RoleEnum.PROFESSOR))
                .orElseGet(() -> userRepository.save(new User(
                        null,
                        "Demo Professor",
                        DEFAULT_PROFESSOR_EMAIL,
                        "placeholder",
                        RoleEnum.PROFESSOR,
                        true
                )));
    }

    private SeedData loadSeedData() {
        ClassPathResource resource = new ClassPathResource(SEED_RESOURCE_PATH);
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, SeedData.class);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load seed data from " + SEED_RESOURCE_PATH, ex);
        }
    }

    private record SeedData(List<SeedCourse> courses, List<SeedQuiz> quizzes) {
    }

    private record SeedCourse(Long id, String title, String description) {
    }

    private record SeedQuiz(
            Long id,
            Long courseId,
            String title,
            String instructions,
            Integer timeLimitMin,
            Boolean available,
            List<SeedQuestion> questions
    ) {
    }

    private record SeedQuestion(
            Integer numQuestion,
            QuestionTypeEnum type,
            String text,
            Integer points,
            List<String> options,
            String rightAnswer,
            String explanation
    ) {
    }
}
