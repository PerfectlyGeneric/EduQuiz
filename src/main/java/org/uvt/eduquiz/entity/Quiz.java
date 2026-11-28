package org.uvt.eduquiz.entity;

import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "quizzes")
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "instructions", nullable = true, columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "time_limit_min", nullable = true)
    private Integer timeLimitMin;

    @Column(name = "available", nullable = false)
    private Boolean available = false;

    @ManyToOne @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne @JoinColumn(name = "created_by", nullable = true)
    private User createdBy;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<QuizQuestion> quizQuestions = new ArrayList<>();

    public Quiz() {}

    public Quiz(Long id, String title, String instructions, Integer timeLimitMin, Boolean available, Course course, User createdBy) {
        this.id = id;
        this.title = title;
        this.instructions = instructions;
        this.timeLimitMin = timeLimitMin;
        this.available = available;
        this.course = course;
        this.createdBy = createdBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Quiz)) return false;

        Quiz other = (Quiz) o;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public Integer getTimeLimitMin() {
        return timeLimitMin;
    }

    public void setTimeLimitMin(Integer timeLimitMin) {
        this.timeLimitMin = timeLimitMin;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public List<QuizQuestion> getQuizQuestions() {
        return quizQuestions;
    }

    public void setQuizQuestions(List<QuizQuestion> quizQuestions) {
        this.quizQuestions = quizQuestions;
    }

    public void addQuestion(Question question, Integer position) {
        this.quizQuestions.add(new QuizQuestion(null, position, this, question));
    }
}
