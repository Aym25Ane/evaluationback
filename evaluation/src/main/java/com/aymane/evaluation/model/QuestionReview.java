package com.aymane.evaluation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionReview {
    private Long questionId;
    private String prompt;
    private QuestionType type;
    private List<AnswerOption> options;
    private Object userAnswer;
    private Object correctAnswer;
    private boolean isCorrect;
    private String explanation;
}
