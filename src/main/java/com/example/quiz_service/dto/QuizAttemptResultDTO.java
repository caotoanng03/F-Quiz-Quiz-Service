package com.example.quiz_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAttemptResultDTO {
    private UUID attemptUuid;
    private String nickname;
    private BigDecimal score;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private Integer timeSpent;
    private String generatedFact;
    private Boolean passed;
    private List<QuestionResultDTO> questionResults;
}
