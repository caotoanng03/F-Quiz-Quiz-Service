package com.example.quiz_service.dto;

import com.example.quiz_service.util.enums.AttemptStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAttemptDTO {
    private UUID uuid;
    private UUID quizUuid;
    private String quizTitle;
    private String nickname;
    private AttemptStatus status;
    private BigDecimal score;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private Integer timeSpent;
    private String generatedFact;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
