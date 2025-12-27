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
@Document(collection = "evaluations")
public class Evaluation {
    @Id
    private Long id;
    private String title;
    private String description;
    private String course;
    private EvaluationType type;
    private EvaluationStatus status;
    private int durationMinutes;
    private int passingScore;
    private Integer score;
    private int questionCount;
    private List<EvaluationQuestion> questions;
    private Instant createdAt;
    private Instant updatedAt;
}
