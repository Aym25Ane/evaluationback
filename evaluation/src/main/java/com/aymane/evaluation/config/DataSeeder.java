package com.aymane.evaluation.config;

import java.time.Instant;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.aymane.evaluation.model.AnswerOption;
import com.aymane.evaluation.model.Evaluation;
import com.aymane.evaluation.model.EvaluationQuestion;
import com.aymane.evaluation.model.EvaluationStatus;
import com.aymane.evaluation.model.EvaluationType;
import com.aymane.evaluation.model.QuestionType;
import com.aymane.evaluation.repository.EvaluationRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedEvaluations(EvaluationRepository evaluationRepository) {
        return args -> {
            if (evaluationRepository.count() > 0) {
                return;
            }

            Instant now = Instant.now();

            Evaluation evaluationOne = Evaluation.builder()
                .id(1L)
                .title("Angular Fundamentals Quiz")
                .description("Core Angular concepts and architecture basics.")
                .course("Angular Foundations")
                .type(EvaluationType.QUIZ)
                .status(EvaluationStatus.NOT_STARTED)
                .durationMinutes(20)
                .passingScore(70)
                .questionCount(6)
                .questions(List.of(
                    new EvaluationQuestion(
                        101L,
                        QuestionType.MCQ,
                        "Which Angular feature enables dependency injection?",
                        10,
                        List.of(
                            new AnswerOption("a", "NgZone"),
                            new AnswerOption("b", "Providers"),
                            new AnswerOption("c", "Signals"),
                            new AnswerOption("d", "Pipes")
                        ),
                        "b"
                    ),
                    new EvaluationQuestion(
                        102L,
                        QuestionType.TRUE_FALSE,
                        "Standalone components can be used without NgModules.",
                        10,
                        null,
                        true
                    ),
                    new EvaluationQuestion(
                        103L,
                        QuestionType.MCQ,
                        "Which directive renders a template based on a condition?",
                        10,
                        List.of(
                            new AnswerOption("a", "ngFor"),
                            new AnswerOption("b", "ngIf"),
                            new AnswerOption("c", "ngSwitch"),
                            new AnswerOption("d", "ngClass")
                        ),
                        "b"
                    ),
                    new EvaluationQuestion(
                        104L,
                        QuestionType.SHORT_ANSWER,
                        "Name one benefit of using Angular Material.",
                        10,
                        null,
                        "consistency"
                    ),
                    new EvaluationQuestion(
                        105L,
                        QuestionType.MCQ,
                        "What does RxJS primarily handle in Angular apps?",
                        10,
                        List.of(
                            new AnswerOption("a", "State management only"),
                            new AnswerOption("b", "Asynchronous streams"),
                            new AnswerOption("c", "Routing"),
                            new AnswerOption("d", "DOM manipulation")
                        ),
                        "b"
                    ),
                    new EvaluationQuestion(
                        106L,
                        QuestionType.TRUE_FALSE,
                        "Angular signals are used for styling components.",
                        10,
                        null,
                        false
                    )
                ))
                .createdAt(now)
                .updatedAt(now)
                .build();

            Evaluation evaluationTwo = Evaluation.builder()
                .id(2L)
                .title("Spring Boot Security Exam")
                .description("Covers JWT, filters, and access control patterns.")
                .course("Secure Backend Systems")
                .type(EvaluationType.EXAM)
                .status(EvaluationStatus.IN_PROGRESS)
                .durationMinutes(60)
                .passingScore(75)
                .questionCount(1)
                .questions(List.of(
                    new EvaluationQuestion(
                        201L,
                        QuestionType.MCQ,
                        "Which Spring component validates JWT tokens?",
                        10,
                        List.of(
                            new AnswerOption("a", "AuthenticationFilter"),
                            new AnswerOption("b", "JwtDecoder"),
                            new AnswerOption("c", "RestTemplate"),
                            new AnswerOption("d", "CrudRepository")
                        ),
                        "b"
                    )
                ))
                .createdAt(now)
                .updatedAt(now)
                .build();

            Evaluation evaluationThree = Evaluation.builder()
                .id(3L)
                .title("UX Evaluation Assignment")
                .description("Design critique and accessibility audit.")
                .course("Product Design Studio")
                .type(EvaluationType.ASSIGNMENT)
                .status(EvaluationStatus.COMPLETED)
                .durationMinutes(45)
                .passingScore(65)
                .score(88)
                .questionCount(1)
                .questions(List.of(
                    new EvaluationQuestion(
                        301L,
                        QuestionType.SHORT_ANSWER,
                        "List two accessibility considerations for forms.",
                        20,
                        null,
                        "labels"
                    )
                ))
                .createdAt(now)
                .updatedAt(now)
                .build();

            evaluationRepository.saveAll(List.of(evaluationOne, evaluationTwo, evaluationThree));
        };
    }
}
