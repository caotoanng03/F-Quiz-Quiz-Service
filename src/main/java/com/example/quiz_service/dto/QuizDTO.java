package com.example.quiz_service.dto;

import com.example.quiz_service.util.enums.QuizDifficulty;
import com.example.quiz_service.util.enums.QuizStatus;
import com.example.quiz_service.util.enums.QuizType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizDTO {
    private UUID uuid;
    private String title;
    private String description;
    private Integer duration;
    private QuizDifficulty difficulty;
    private QuizType quizType;
    private Integer maxAttempts;
    private Boolean showCorrectAnswers;
    private Boolean shuffleQuestions;
    private Boolean shuffleOptions;
    private Boolean generateFact;
    private QuizStatus status;
    private Integer questionCount;
    private Long totalAttempts;
    private UUID createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}

