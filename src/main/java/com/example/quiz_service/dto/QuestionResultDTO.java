package com.example.quiz_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResultDTO {
    private UUID questionUuid;
    private String questionContent;
    private UUID selectedAnswerUuid;
    private String selectedAnswerContent;
    private String answerText;
    private Boolean isCorrect;
    private BigDecimal pointsEarned;
    private Integer timeSpent;
    private String correctAnswerContent; // Shown if showCorrectAnswers = true
}
