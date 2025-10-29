package com.example.quiz_service.dto;


import com.example.quiz_service.util.enums.AnswerOptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerOptionDTO {
    private UUID uuid;
    private String content;
    private Boolean isCorrect;
    private Integer order;
    private AnswerOptionStatus status;
}
