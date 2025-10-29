package com.example.quiz_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteQuizAttemptRequest {
    @NotNull(message = "Attempt UUID is required")
    private UUID attemptUuid;

    @NotEmpty(message = "Responses are required")
    @Valid
    private List<SubmitAnswerRequest> responses;
}

