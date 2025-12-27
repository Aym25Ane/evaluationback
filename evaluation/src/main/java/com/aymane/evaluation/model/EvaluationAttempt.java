package com.aymane.evaluation.model;

import java.time.Instant;
import java.util.Map;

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
@Document(collection = "evaluation_attempts")
public class EvaluationAttempt {
    @Id
    private String id;
    private Long evaluationId;
    private String userId;
    private Map<String, Object> answers;
    private Instant startedAt;
    private Instant updatedAt;
}
