package org.uvt.eduquiz.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "attempt_answers", uniqueConstraints = @UniqueConstraint(columnNames = {"attempt_id", "question_id"}))
public class AttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") private Long id;

    @Column(name = "text_answer", nullable = true, columnDefinition = "TEXT")
    private String textAnswer;

    @Column(name = "is_correct", nullable = true)
    private Boolean correct;

    @Column(name = "points_awarded", nullable = true, precision = 7, scale = 2)
    private BigDecimal pointsAwarded;

    @ManyToOne
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToMany
    @JoinTable(name = "selected_option", joinColumns = @JoinColumn(name = "attempt_answer_id"), inverseJoinColumns = @JoinColumn(name = "option_id"))
    private Set<AnswerOption> selectedOptions = new HashSet<>();

    public AttemptAnswer() {}

    public AttemptAnswer(Long id, String textAnswer, Boolean correct, BigDecimal pointsAwarded, QuizAttempt attempt, Question question) {
        this.id = id;
        this.textAnswer = textAnswer;
        this.correct = correct;
        this.pointsAwarded = pointsAwarded;
        this.attempt = attempt;
        this.question = question;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AttemptAnswer)) return false;

        AttemptAnswer other = (AttemptAnswer) o;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTextAnswer() {
        return textAnswer;
    }

    public void setTextAnswer(String textAnswer) {
        this.textAnswer = textAnswer;
    }

    public Boolean getCorrect() {
        return correct;
    }

    public void setCorrect(Boolean correct) {
        this.correct = correct;
    }

    public BigDecimal getPointsAwarded() {
        return pointsAwarded;
    }

    public void setPointsAwarded(BigDecimal pointsAwarded) {
        this.pointsAwarded = pointsAwarded;
    }

    public QuizAttempt getAttempt() {
        return attempt;
    }

    public void setAttempt(QuizAttempt attempt) {
        this.attempt = attempt;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Set<AnswerOption> getSelectedOptions() {
        return selectedOptions;
    }

    public void setSelectedOptions(Set<AnswerOption> selectedOptions) {
        this.selectedOptions = selectedOptions;
    }
}
