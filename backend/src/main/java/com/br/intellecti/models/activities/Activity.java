package com.br.intellecti.models.activities;

import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.models.enums.ActivityType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Material/atividade dentro de uma pasta de tema. */
@Entity
@Table(name = "activity")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private ActivityTopic topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType type;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "external_url", length = 1000)
    private String externalUrl;

    @Column(nullable = false)
    private Integer points = 0;

    @Column(name = "available_at")
    private LocalDate availableAt;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "weekly_review", nullable = false)
    private Boolean weeklyReview = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityStatus status = ActivityStatus.DRAFT;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex = 0;

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<ActivityQuestion> questions = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public List<ActivityQuestion> getQuestions() {
        return questions;
    }

    /** Pontuação máxima: soma das questões (quiz/teste) ou o valor da atividade. */
    public int maxScore() {
        if (type != null && type.hasQuestions()) {
            return questions.stream().mapToInt(q -> q.getPoints() == null ? 0 : q.getPoints()).sum();
        }
        return points == null ? 0 : points;
    }

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public boolean isPublished() {
        return status == ActivityStatus.PUBLISHED;
    }

    public UUID getId() {
        return id;
    }

    public ActivityTopic getTopic() {
        return topic;
    }

    public void setTopic(ActivityTopic topic) {
        this.topic = topic;
    }

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getExternalUrl() {
        return externalUrl;
    }

    public void setExternalUrl(String externalUrl) {
        this.externalUrl = externalUrl;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public LocalDate getAvailableAt() {
        return availableAt;
    }

    public void setAvailableAt(LocalDate availableAt) {
        this.availableAt = availableAt;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Boolean getWeeklyReview() {
        return weeklyReview;
    }

    public void setWeeklyReview(Boolean weeklyReview) {
        this.weeklyReview = weeklyReview;
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
