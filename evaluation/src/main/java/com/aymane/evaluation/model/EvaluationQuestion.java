package com.aymane.evaluation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationQuestion {
    private Long id;
    private QuestionType type;
    private String prompt;
    private int points;
    private List<AnswerOption> options;
    private Object correctAnswer;
}
