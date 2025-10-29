package com.example.quiz_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAnswerRequest {
    @NotNull(message = "Question UUID is required")
    private UUID questionUuid;

    private UUID answerOptionUuid; // For multiple choice

    private String answerText; // For short answer/rating

    private Integer timeSpent; // Time spent on this question
}
