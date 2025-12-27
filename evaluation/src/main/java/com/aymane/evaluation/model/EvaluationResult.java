package com.aymane.evaluation.model;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "evaluation_results")
public class EvaluationResult {
    @Id
    private String id;
    private Long evaluationId;
    private String userId;
    private int score;
    private int passingScore;
    private boolean passed;
    private int totalQuestions;
    private int correctCount;
    private List<QuestionReview> reviews;
    private Instant createdAt;
}
