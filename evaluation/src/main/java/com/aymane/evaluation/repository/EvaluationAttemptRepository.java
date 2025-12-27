package com.aymane.evaluation.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aymane.evaluation.model.EvaluationAttempt;

public interface EvaluationAttemptRepository extends MongoRepository<EvaluationAttempt, String> {
    Optional<EvaluationAttempt> findByEvaluationIdAndUserId(Long evaluationId, String userId);
}
