package com.example.quiz_service.domain;

import com.example.quiz_service.util.enums.QuizDifficulty;
import com.example.quiz_service.util.enums.QuizStatus;
import com.example.quiz_service.util.enums.QuizType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {
    private Long id;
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
    private UUID createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private UUID modifiedBy;
    private LocalDateTime deletedAt;
    private UUID deletedBy;

    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean canBePublished() {
        return !questions.isEmpty() && status == QuizStatus.DRAFT;
    }

    public boolean isPublished() {
        return status == QuizStatus.PUBLISHED;
    }
}
