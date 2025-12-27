package com.aymane.evaluation.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.aymane.evaluation.dto.CreateEvaluationRequest;
import com.aymane.evaluation.dto.DashboardStats;
import com.aymane.evaluation.dto.SaveAnswerRequest;
import com.aymane.evaluation.model.Evaluation;
import com.aymane.evaluation.model.EvaluationAttempt;
import com.aymane.evaluation.model.EvaluationQuestion;
import com.aymane.evaluation.model.EvaluationResult;
import com.aymane.evaluation.model.EvaluationStatus;
import com.aymane.evaluation.model.QuestionReview;
import com.aymane.evaluation.model.QuestionType;
import com.aymane.evaluation.repository.EvaluationAttemptRepository;
import com.aymane.evaluation.repository.EvaluationRepository;
import com.aymane.evaluation.repository.EvaluationResultRepository;

import lombok.RequiredArgsConstructor;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private static final String DEMO_USER_ID = "demo-user";

    private final EvaluationRepository evaluationRepository;
    private final EvaluationAttemptRepository attemptRepository;
    private final EvaluationResultRepository resultRepository;

    public List<Evaluation> getEvaluations() {
        return evaluationRepository.findAll();
    }

    public DashboardStats getDashboardStats() {
        List<Evaluation> evaluations = evaluationRepository.findAll();
        long total = evaluations.size();
        long completed = evaluations.stream()
            .filter(evaluation -> evaluation.getStatus() == EvaluationStatus.COMPLETED)
            .count();
        long pending = total - completed;
        List<Integer> scores = evaluations.stream()
            .map(Evaluation::getScore)
            .filter(score -> score != null)
            .toList();
        int averageScore = scores.isEmpty()
            ? 0
            : Math.round((float) scores.stream().mapToInt(Integer::intValue).sum() / scores.size());

        return new DashboardStats(total, completed, pending, averageScore);
    }

    public Evaluation getEvaluation(Long id) {
        return evaluationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Evaluation not found"));
    }

    public List<EvaluationQuestion> getQuestions(Long evaluationId) {
        Evaluation evaluation = getEvaluation(evaluationId);
        return Optional.ofNullable(evaluation.getQuestions()).orElseGet(List::of);
    }

    public Evaluation createEvaluation(CreateEvaluationRequest request) {
        long nextId = evaluationRepository.findTopByOrderByIdDesc()
            .map(Evaluation::getId)
            .orElse(0L) + 1;

        List<EvaluationQuestion> questions = new ArrayList<>(
            Optional.ofNullable(request.questions()).orElseGet(List::of)
        );
        assignQuestionIds(questions);

        Instant now = Instant.now();
        Evaluation evaluation = Evaluation.builder()
            .id(nextId)
            .title(request.title())
            .description(request.description())
            .course(request.course())
            .type(request.type())
            .status(EvaluationStatus.NOT_STARTED)
            .durationMinutes(request.durationMinutes())
            .passingScore(request.passingScore())
            .questionCount(questions.size())
            .questions(questions)
            .createdAt(now)
            .updatedAt(now)
            .build();

        return evaluationRepository.save(evaluation);
    }

    public EvaluationAttempt saveAnswer(Long evaluationId, SaveAnswerRequest request) {
        Evaluation evaluation = getEvaluation(evaluationId);
        EvaluationAttempt attempt = attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
            .orElseGet(() -> EvaluationAttempt.builder()
                .evaluationId(evaluationId)
                .userId(DEMO_USER_ID)
                .answers(new HashMap<>())
                .startedAt(Instant.now())
                .build());

        attempt.getAnswers().put(String.valueOf(request.questionId()), request.answer());
        attempt.setUpdatedAt(Instant.now());
        EvaluationAttempt saved = attemptRepository.save(attempt);

        if (evaluation.getStatus() == EvaluationStatus.NOT_STARTED) {
            evaluation.setStatus(EvaluationStatus.IN_PROGRESS);
            evaluation.setUpdatedAt(Instant.now());
            evaluationRepository.save(evaluation);
        }

        return saved;
    }

    public EvaluationAttempt getAttempt(Long evaluationId) {
        return attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID).orElse(null);
    }

    public EvaluationResult submitEvaluation(Long evaluationId) {
        Evaluation evaluation = getEvaluation(evaluationId);
        EvaluationAttempt attempt = attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
            .orElseGet(() -> EvaluationAttempt.builder()
                .evaluationId(evaluationId)
                .userId(DEMO_USER_ID)
                .answers(new HashMap<>())
                .startedAt(Instant.now())
                .updatedAt(Instant.now())
                .build());

        EvaluationResult result = evaluate(evaluation, attempt);
        EvaluationResult saved = resultRepository.save(result);

        evaluation.setStatus(EvaluationStatus.COMPLETED);
        evaluation.setScore(result.getScore());
        evaluation.setUpdatedAt(Instant.now());
        evaluationRepository.save(evaluation);

        return saved;
    }

    public EvaluationResult getResult(Long evaluationId) {
        Evaluation evaluation = getEvaluation(evaluationId);
        return resultRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
            .orElseGet(() -> {
                EvaluationAttempt attempt = attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
                    .orElseGet(() -> EvaluationAttempt.builder()
                        .evaluationId(evaluationId)
                        .userId(DEMO_USER_ID)
                        .answers(new HashMap<>())
                        .startedAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build());
                EvaluationResult result = evaluate(evaluation, attempt);
                return resultRepository.save(result);
            });
    }

    private EvaluationResult evaluate(Evaluation evaluation, EvaluationAttempt attempt) {
        List<EvaluationQuestion> questions = Optional.ofNullable(evaluation.getQuestions()).orElseGet(List::of);
        Map<String, Object> answers = Optional.ofNullable(attempt.getAnswers()).orElseGet(Map::of);

        List<QuestionReview> reviews = questions.stream()
            .map(question -> buildReview(question, answers.get(String.valueOf(question.getId()))))
            .toList();

        int correctCount = (int) reviews.stream().filter(QuestionReview::isCorrect).count();
        int totalQuestions = questions.size();
        int score = totalQuestions == 0
            ? 0
            : Math.round((float) correctCount / totalQuestions * 100);

        return EvaluationResult.builder()
            .evaluationId(evaluation.getId())
            .userId(DEMO_USER_ID)
            .score(score)
            .passingScore(evaluation.getPassingScore())
            .passed(score >= evaluation.getPassingScore())
            .totalQuestions(totalQuestions)
            .correctCount(correctCount)
            .reviews(reviews)
            .createdAt(Instant.now())
            .build();
    }

    private QuestionReview buildReview(EvaluationQuestion question, Object userAnswer) {
        Object correctAnswer = question.getCorrectAnswer();
        boolean isCorrect = compareAnswer(userAnswer, correctAnswer, question.getType());

        return QuestionReview.builder()
            .questionId(question.getId())
            .prompt(question.getPrompt())
            .type(question.getType())
            .options(question.getOptions())
            .userAnswer(userAnswer)
            .correctAnswer(correctAnswer)
            .isCorrect(isCorrect)
            .explanation(question.getType() == QuestionType.SHORT_ANSWER
                ? "Responses are matched loosely for quick feedback."
                : null)
            .build();
    }

    private boolean compareAnswer(Object userAnswer, Object correctAnswer, QuestionType type) {
        if (userAnswer == null || correctAnswer == null) {
            return false;
        }

        return switch (type) {
            case SHORT_ANSWER -> String.valueOf(userAnswer).trim().toLowerCase()
                .contains(String.valueOf(correctAnswer).trim().toLowerCase());
            case TRUE_FALSE -> Boolean.parseBoolean(String.valueOf(userAnswer))
                == Boolean.parseBoolean(String.valueOf(correctAnswer));
            case MCQ -> String.valueOf(userAnswer).trim().equalsIgnoreCase(String.valueOf(correctAnswer).trim());
        };
    }

    private void assignQuestionIds(List<EvaluationQuestion> questions) {
        long nextId = questions.stream()
            .map(EvaluationQuestion::getId)
            .filter(id -> id != null)
            .max(Comparator.naturalOrder())
            .orElse(0L) + 1;

        for (EvaluationQuestion question : questions) {
            if (question.getId() == null) {
                question.setId(nextId++);
            }
            if (question.getType() == QuestionType.MCQ && question.getOptions() != null) {
                question.getOptions().stream()
                    .filter(option -> option.getId() == null)
                    .forEach(option -> option.setId(String.valueOf(option.getText())));
            }
            if (question.getType() == QuestionType.SHORT_ANSWER && question.getCorrectAnswer() != null) {
                String normalized = String.valueOf(question.getCorrectAnswer()).trim();
                if (!StringUtils.hasText(normalized)) {
                    question.setCorrectAnswer(null);
                }
            }
        }
    }
}
