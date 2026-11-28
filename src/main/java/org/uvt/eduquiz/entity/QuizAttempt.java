package org.uvt.eduquiz.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import org.uvt.eduquiz.entity.enums.AttemptStatusEnum;

@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "started_at", nullable = false)
    private Timestamp startedAt = new Timestamp(System.currentTimeMillis());

    @Column(name = "submitted_at", nullable = true)
    private Timestamp submittedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private AttemptStatusEnum status = AttemptStatusEnum.IN_PROGRESS;

    @Column(name = "total_score", nullable = true, precision = 7, scale = 2)
    private BigDecimal totalScore;

    @ManyToOne
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AttemptAnswer> answers = new ArrayList<>();

    public QuizAttempt() {}

    public QuizAttempt(Long id, Timestamp startedAt, Timestamp submittedAt, AttemptStatusEnum status, BigDecimal totalScore, Quiz quiz, User student) {
        this.id = id;
        this.startedAt = startedAt;
        this.submittedAt = submittedAt;
        this.status = status;
        this.totalScore = totalScore;
        this.quiz = quiz;
        this.student = student;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QuizAttempt)) return false;

        QuizAttempt other = (QuizAttempt) o;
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

    public Timestamp getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Timestamp startedAt) {
        this.startedAt = startedAt;
    }

    public Timestamp getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Timestamp submittedAt) {
        this.submittedAt = submittedAt;
    }

    public AttemptStatusEnum getStatus() {
        return status;
    }

    public void setStatus(AttemptStatusEnum status) {
        this.status = status;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public List<AttemptAnswer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AttemptAnswer> answers) {
        this.answers = answers;
    }

    public void addAnswer(AttemptAnswer answer) {
        this.answers.add(answer);
        answer.setAttempt(this);
    }
}
