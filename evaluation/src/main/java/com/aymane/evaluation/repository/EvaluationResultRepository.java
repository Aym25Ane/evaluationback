package com.aymane.evaluation.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aymane.evaluation.model.EvaluationResult;

public interface EvaluationResultRepository extends MongoRepository<EvaluationResult, String> {
    Optional<EvaluationResult> findByEvaluationIdAndUserId(Long evaluationId, String userId);
}
