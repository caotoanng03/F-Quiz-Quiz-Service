package com.example.quiz_service.domain;


import com.example.quiz_service.util.enums.AnswerOptionStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerOption {
    private Long id;
    private UUID uuid;
    private Long questionId;
    private String content;
    private Boolean isCorrect;
    private Integer order;
    private AnswerOptionStatus status;
    private UUID createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID updatedBy;
    private LocalDateTime deletedAt;
    private UUID deletedBy;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
