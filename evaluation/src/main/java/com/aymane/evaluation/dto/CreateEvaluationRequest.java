package com.aymane.evaluation.dto;

import java.util.List;

import com.aymane.evaluation.model.EvaluationQuestion;
import com.aymane.evaluation.model.EvaluationType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateEvaluationRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotBlank String course,
    @NotNull EvaluationType type,
    @Min(5) int durationMinutes,
    @Min(0) @Max(100) int passingScore,
    List<EvaluationQuestion> questions
) {}
