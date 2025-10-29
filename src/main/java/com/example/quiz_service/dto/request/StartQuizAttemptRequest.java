package com.example.quiz_service.dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class StartQuizAttemptRequest {
    @NotNull(message = "Quiz UUID is required")
    private UUID quizUuid;

    @NotBlank(message = "Nickname is required")
    private String nickname;
}
