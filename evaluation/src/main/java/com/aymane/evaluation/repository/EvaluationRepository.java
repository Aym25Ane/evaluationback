package com.aymane.evaluation.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aymane.evaluation.model.Evaluation;

public interface EvaluationRepository extends MongoRepository<Evaluation, Long> {
    Optional<Evaluation> findTopByOrderByIdDesc();
}
