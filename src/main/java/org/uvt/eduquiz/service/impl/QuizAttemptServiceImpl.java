package org.uvt.eduquiz.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;
import org.uvt.eduquiz.dto.AnswerSubmissionResponse;
import org.uvt.eduquiz.dto.QuestionResultItem;
import org.uvt.eduquiz.dto.QuestionView;
import org.uvt.eduquiz.dto.QuizFinalizeResponse;
import org.uvt.eduquiz.dto.SubmitAnswerRequest;
import org.uvt.eduquiz.entity.AnswerOption;
import org.uvt.eduquiz.entity.AttemptAnswer;
import org.uvt.eduquiz.entity.Question;
import org.uvt.eduquiz.entity.Quiz;
import org.uvt.eduquiz.entity.QuizAttempt;
import org.uvt.eduquiz.entity.QuizQuestion;
import org.uvt.eduquiz.entity.User;
import org.uvt.eduquiz.entity.enums.AttemptStatusEnum;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;
import org.uvt.eduquiz.entity.enums.RoleEnum;
import org.uvt.eduquiz.repository.AttemptAnswerRepository;
import org.uvt.eduquiz.repository.QuizAttemptRepository;
import org.uvt.eduquiz.repository.UserRepository;
import org.uvt.eduquiz.service.QuizAttemptService;
import org.uvt.eduquiz.service.QuizService;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuizAttemptServiceImpl implements QuizAttemptService {

    private static final String DEFAULT_STUDENT_EMAIL = "student@eduquiz.local";

    private final QuizService quizService;
    private final QuizAttemptRepository quizAttemptRepository;
    private final AttemptAnswerRepository attemptAnswerRepository;
    private final UserRepository userRepository;

    public QuizAttemptServiceImpl(
            QuizService quizService,
            QuizAttemptRepository quizAttemptRepository,
            AttemptAnswerRepository attemptAnswerRepository,
            UserRepository userRepository
    ) {
        this.quizService = quizService;
        this.quizAttemptRepository = quizAttemptRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.userRepository = userRepository;
    }

    @Override
    public QuestionView getQuestionView(Long courseId, Long quizId, Integer numQuestion) {
        Quiz quiz = quizService.loadAvailableQuiz(courseId, quizId);
        Question question = resolveQuestionAt(quiz, numQuestion);
        User student = resolveCurrentStudent();

        String previousAnswer = findInProgressAttempt(quiz.getId(), student.getId())
                .flatMap(attempt -> attemptAnswerRepository.findByAttemptIdAndQuestionId(attempt.getId(), question.getId()))
                .map(this::extractStoredAnswerText)
                .orElse(null);

        List<String> options = question.getType() == QuestionTypeEnum.TEXT
                ? null
                : question.getOptions().stream().map(AnswerOption::getText).toList();

        return new QuestionView(
                numQuestion,
                quiz.getQuizQuestions().size(),
                question.getText(),
                question.getPoints().doubleValue(),
                question.getType(),
                options,
                previousAnswer
        );
    }

    @Override
    public AnswerSubmissionResponse submitAnswer(
            Long courseId,
            Long quizId,
            Integer numQuestion,
            SubmitAnswerRequest request
    ) {
        Quiz quiz = quizService.loadAvailableQuiz(courseId, quizId);
        Question question = resolveQuestionAt(quiz, numQuestion);
        User student = resolveCurrentStudent();
        QuizAttempt attempt = findOrCreateInProgressAttempt(quiz, student);

        String submitted = request != null && request.answer() != null ? request.answer().trim() : "";
        GradingResult grading = gradeAnswer(question, submitted);

        AttemptAnswer attemptAnswer = attemptAnswerRepository
                .findByAttemptIdAndQuestionId(attempt.getId(), question.getId())
                .orElseGet(() -> new AttemptAnswer(null, null, false, BigDecimal.ZERO, attempt, question));

        attemptAnswer.setTextAnswer(
                grading.matchedOption() != null ? grading.matchedOption().getText() : submitted
        );
        attemptAnswer.getSelectedOptions().clear();
        if (grading.matchedOption() != null) {
            attemptAnswer.getSelectedOptions().add(grading.matchedOption());
        }
        attemptAnswer.setCorrect(grading.correct());

        double pointsAwarded = grading.correct() ? question.getPoints().doubleValue() : 0.0;
        attemptAnswer.setPointsAwarded(BigDecimal.valueOf(pointsAwarded));
        attemptAnswerRepository.save(attemptAnswer);

        String explanation = grading.correct() ? null : question.getExplanation();
        String message = grading.correct()
                ? "Correct answer!"
                : (explanation != null && !explanation.isBlank() ? explanation : "Incorrect answer.");

        return new AnswerSubmissionResponse(grading.correct(), message, explanation, pointsAwarded);
    }

    @Override
    public QuizFinalizeResponse finalizeQuiz(Long courseId, Long quizId) {
        Quiz quiz = quizService.loadAvailableQuiz(courseId, quizId);
        User student = resolveCurrentStudent();
        QuizAttempt attempt = findOrCreateInProgressAttempt(quiz, student);

        Map<Long, AttemptAnswer> answersByQuestionId = attemptAnswerRepository.findByAttemptId(attempt.getId())
                .stream()
                .collect(Collectors.toMap(
                        answer -> answer.getQuestion().getId(),
                        Function.identity(),
                        (first, second) -> second
                ));

        List<QuizQuestion> quizQuestions = quiz.getQuizQuestions();
        List<QuestionResultItem> questionResults = new ArrayList<>(quizQuestions.size());
        double finalScore = 0.0;
        double maxScore = 0.0;
        int answeredCount = 0;

        for (int i = 0; i < quizQuestions.size(); i++) {
            int numQuestion = i + 1;
            Question question = quizQuestions.get(i).getQuestion();
            AttemptAnswer saved = answersByQuestionId.get(question.getId());

            String studentAnswer = saved != null ? extractStoredAnswerText(saved) : null;
            boolean isCorrect = saved != null && Boolean.TRUE.equals(saved.getCorrect());
            double pointsAwarded = saved != null && saved.getPointsAwarded() != null
                    ? saved.getPointsAwarded().doubleValue()
                    : 0.0;
            double maxPoints = question.getPoints().doubleValue();
            String explanation = isCorrect ? null : question.getExplanation();

            if (studentAnswer != null && !studentAnswer.isEmpty()) {
                answeredCount++;
            }
            finalScore += pointsAwarded;
            maxScore += maxPoints;

            questionResults.add(new QuestionResultItem(
                    numQuestion,
                    question.getText(),
                    studentAnswer,
                    isCorrect,
                    pointsAwarded,
                    maxPoints,
                    explanation
            ));
        }

        attempt.setStatus(AttemptStatusEnum.SUBMITTED);
        attempt.setSubmittedAt(new Timestamp(System.currentTimeMillis()));
        attempt.setTotalScore(BigDecimal.valueOf(finalScore));
        quizAttemptRepository.save(attempt);

        return new QuizFinalizeResponse(
                quiz.getId(),
                quiz.getCourse().getId(),
                quiz.getTitle(),
                finalScore,
                maxScore,
                answeredCount,
                quizQuestions.size(),
                questionResults
        );
    }

    private Question resolveQuestionAt(Quiz quiz, Integer numQuestion) {
        List<QuizQuestion> quizQuestions = quiz.getQuizQuestions();
        if (numQuestion == null || numQuestion < 1 || numQuestion > quizQuestions.size()) {
            throw new ResourceNotFoundException(
                    "Question " + numQuestion + " not found in quiz " + quiz.getId());
        }
        return quizQuestions.get(numQuestion - 1).getQuestion();
    }

    private Optional<QuizAttempt> findInProgressAttempt(Long quizId, Long studentId) {
        return quizAttemptRepository.findFirstByQuizIdAndStudentIdAndStatusOrderByStartedAtDesc(
                quizId, studentId, AttemptStatusEnum.IN_PROGRESS);
    }

    private QuizAttempt findOrCreateInProgressAttempt(Quiz quiz, User student) {
        return findInProgressAttempt(quiz.getId(), student.getId())
                .orElseGet(() -> {
                    QuizAttempt attempt = new QuizAttempt();
                    attempt.setQuiz(quiz);
                    attempt.setStudent(student);
                    attempt.setStatus(AttemptStatusEnum.IN_PROGRESS);
                    attempt.setStartedAt(new Timestamp(System.currentTimeMillis()));
                    return quizAttemptRepository.save(attempt);
                });
    }

    /**
     * Resolves the active student until authentication is wired into SecurityConfig.
     */
    private User resolveCurrentStudent() {
        return userRepository.findByEmail(DEFAULT_STUDENT_EMAIL)
                .or(() -> userRepository.findFirstByRoleOrderByIdAsc(RoleEnum.STUDENT))
                .orElseGet(() -> userRepository.save(new User(
                        null,
                        "Default Student",
                        DEFAULT_STUDENT_EMAIL,
                        "placeholder",
                        RoleEnum.STUDENT,
                        true
                )));
    }

    private String extractStoredAnswerText(AttemptAnswer answer) {
        if (answer.getTextAnswer() != null) {
            return answer.getTextAnswer();
        }
        return answer.getSelectedOptions().stream()
                .findFirst()
                .map(AnswerOption::getText)
                .orElse(null);
    }

    private GradingResult gradeAnswer(Question question, String submitted) {
        if (submitted.isEmpty()) {
            return new GradingResult(false, null);
        }

        if (question.getType() == QuestionTypeEnum.SINGLE_CHOICE) {
            AnswerOption matched = question.getOptions().stream()
                    .filter(opt -> opt.getText() != null && opt.getText().trim().equalsIgnoreCase(submitted))
                    .findFirst()
                    .orElse(null);

            boolean hasFlaggedCorrectOption = question.getOptions().stream()
                    .anyMatch(opt -> Boolean.TRUE.equals(opt.getCorrect()));

            boolean isCorrect = hasFlaggedCorrectOption
                    ? (matched != null && Boolean.TRUE.equals(matched.getCorrect()))
                    : matchesRightAnswer(question, submitted);
            return new GradingResult(isCorrect, matched);
        }

        return new GradingResult(matchesRightAnswer(question, submitted), null);
    }

    private boolean matchesRightAnswer(Question question, String submitted) {
        return question.getRightAnswer() != null
                && submitted.equalsIgnoreCase(question.getRightAnswer().trim());
    }

    private record GradingResult(boolean correct, AnswerOption matchedOption) {
    }
}
