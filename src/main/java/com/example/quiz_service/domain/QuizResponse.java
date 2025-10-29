package com.example.quiz_service.domain;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizResponse {
    private Long id;
    private Long attemptId;
    private Long questionId;
    private Long answerOptionId;
    private String answerText;
    private Boolean isCorrect;
    private BigDecimal pointsEarned;
    private Integer timeSpent;
    private LocalDateTime createdAt;
}