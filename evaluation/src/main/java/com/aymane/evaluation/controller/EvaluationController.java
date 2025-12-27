package com.aymane.evaluation.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aymane.evaluation.dto.CreateEvaluationRequest;
import com.aymane.evaluation.dto.DashboardStats;
import com.aymane.evaluation.dto.SaveAnswerRequest;
import com.aymane.evaluation.model.Evaluation;
import com.aymane.evaluation.model.EvaluationAttempt;
import com.aymane.evaluation.model.EvaluationQuestion;
import com.aymane.evaluation.model.EvaluationResult;
import com.aymane.evaluation.service.EvaluationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @GetMapping
    public List<Evaluation> getEvaluations() {
        return evaluationService.getEvaluations();
    }

    @GetMapping("/stats")
    public DashboardStats getStats() {
        return evaluationService.getDashboardStats();
    }

    @GetMapping("/{id}")
    public Evaluation getEvaluation(@PathVariable Long id) {
        return evaluationService.getEvaluation(id);
    }

    @GetMapping("/{id}/questions")
    public List<EvaluationQuestion> getQuestions(@PathVariable Long id) {
        return evaluationService.getQuestions(id);
    }

    @PostMapping
    public Evaluation createEvaluation(@Validated @RequestBody CreateEvaluationRequest request) {
        return evaluationService.createEvaluation(request);
    }

    @PatchMapping("/{id}/attempts")
    public EvaluationAttempt saveAnswer(
        @PathVariable Long id,
        @Validated @RequestBody SaveAnswerRequest request
    ) {
        return evaluationService.saveAnswer(id, request);
    }

    @GetMapping("/{id}/attempts/me")
    public ResponseEntity<EvaluationAttempt> getAttempt(@PathVariable Long id) {
        return ResponseEntity.ok(evaluationService.getAttempt(id));
    }

    @PostMapping("/{id}/submit")
    public EvaluationResult submitEvaluation(@PathVariable Long id) {
        return evaluationService.submitEvaluation(id);
    }

    @GetMapping("/{id}/results/me")
    public EvaluationResult getResult(@PathVariable Long id) {
        return evaluationService.getResult(id);
    }
}
