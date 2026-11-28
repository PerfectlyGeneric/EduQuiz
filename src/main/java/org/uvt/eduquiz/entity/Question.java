package org.uvt.eduquiz.entity;

import jakarta.persistence.*;

import java.util.*;
import org.uvt.eduquiz.entity.enums.DifficultyEnum;
import org.uvt.eduquiz.entity.enums.QuestionTypeEnum;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private QuestionTypeEnum type = QuestionTypeEnum.SINGLE_CHOICE;

    @Column(name = "text", nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "right_answer", nullable = true)
    private String rightAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 10)
    private DifficultyEnum difficulty = DifficultyEnum.MEDIUM;

    @Column(name = "points", nullable = false)
    private Integer points = 1;

    @Column(name = "explanation", nullable = true, columnDefinition = "TEXT")
    private String explanation;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = true)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = true)
    private User createdBy;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true) @OrderBy("position ASC")
    private List<AnswerOption> options = new ArrayList<>();

    public Question() {}

    public Question(Long id, QuestionTypeEnum type, String text, String rightAnswer, DifficultyEnum difficulty, Integer points, String explanation, Course course, Category category, User createdBy) {
        this.id = id;
        this.type = type;
        this.text = text;
        this.rightAnswer = rightAnswer;
        this.difficulty = difficulty;
        this.points = points;
        this.explanation = explanation;
        this.course = course;
        this.category = category;
        this.createdBy = createdBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Question)) return false;

        Question other = (Question) o;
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

    public QuestionTypeEnum getType() {
        return type;
    }

    public void setType(QuestionTypeEnum type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getRightAnswer() {
        return rightAnswer;
    }

    public void setRightAnswer(String rightAnswer) {
        this.rightAnswer = rightAnswer;
    }

    public DifficultyEnum getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyEnum difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public List<AnswerOption> getOptions() {
        return options;
    }

    public void setOptions(List<AnswerOption> options) {
        this.options = options;
    }

    public void addOption(AnswerOption option) {
        this.options.add(option);
        option.setQuestion(this);
    }
}
