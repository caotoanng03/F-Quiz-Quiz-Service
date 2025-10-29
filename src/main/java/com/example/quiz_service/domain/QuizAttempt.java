package com.example.quiz_service.domain;


import com.example.quiz_service.util.enums.AttemptStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAttempt {
    private Long id;
    private UUID uuid;
    private Long quizId;
    private String nickname;
    private AttemptStatus status;
    private BigDecimal score;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private Integer timeSpent;
    private String generatedFact;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;

    @Builder.Default
    private List<QuizResponse> responses = new ArrayList<>();

    public boolean isCompleted() {
        return status == AttemptStatus.COMPLETED;
    }

    public boolean isInProgress() {
        return status == AttemptStatus.IN_PROGRESS;
    }

    public void complete() {
        this.status = AttemptStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }
}
