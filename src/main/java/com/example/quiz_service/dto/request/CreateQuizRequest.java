package com.example.quiz_service.dto.request;

import com.example.quiz_service.util.enums.QuizDifficulty;
import com.example.quiz_service.util.enums.QuizType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuizRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private Integer duration;

    private QuizDifficulty difficulty;

    @NotNull(message = "Quiz type is required")
    private QuizType quizType;

    private Integer maxAttempts;

    private Boolean showCorrectAnswers = true;

    private Boolean shuffleQuestions = false;

    private Boolean shuffleOptions = false;

    private Boolean generateFact = false;
}
