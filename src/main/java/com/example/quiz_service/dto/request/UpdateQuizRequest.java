package com.example.quiz_service.dto.request;

import com.example.quiz_service.util.enums.QuizDifficulty;
import com.example.quiz_service.util.enums.QuizStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateQuizRequest {
    private String title;
    private String description;
    private Integer duration;
    private QuizDifficulty difficulty;
    private Integer maxAttempts;
    private Boolean showCorrectAnswers;
    private Boolean shuffleQuestions;
    private Boolean shuffleOptions;
    private Boolean generateFact;
    private QuizStatus status;
}
