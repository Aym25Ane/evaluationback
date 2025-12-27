package com.aymane.evaluation.dto;

public record DashboardStats(
    long total,
    long completed,
    long pending,
    int averageScore
) {}
