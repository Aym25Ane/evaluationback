package com.aymane.evaluation.dto;

import jakarta.validation.constraints.NotNull;

public record SaveAnswerRequest(
    @NotNull Long questionId,
    @NotNull Object answer
) {}
