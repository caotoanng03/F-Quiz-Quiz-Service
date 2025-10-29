package com.example.quiz_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAnswerOptionRequest {
    @NotBlank(message = "Content is required")
    private String content;

    private Boolean isCorrect = false;

    private Integer order;
}
