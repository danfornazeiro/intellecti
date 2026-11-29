package com.br.intellecti.models.activities;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "activity_submission_answer")
public class SubmissionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "submission_id", nullable = false)
    private ActivitySubmission submission;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private ActivityQuestion question;

    @Column(columnDefinition = "TEXT")
    private String answer;

    @Column(nullable = false)
    private Boolean correct = false;

    @Column(name = "points_earned", nullable = false)
    private Integer pointsEarned = 0;

    public UUID getId() {
        return id;
    }

    public ActivitySubmission getSubmission() {
        return submission;
    }

    public void setSubmission(ActivitySubmission submission) {
        this.submission = submission;
    }

    public ActivityQuestion getQuestion() {
        return question;
    }

    public void setQuestion(ActivityQuestion question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Boolean getCorrect() {
        return correct;
    }

    public void setCorrect(Boolean correct) {
        this.correct = correct;
    }

    public Integer getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
}
