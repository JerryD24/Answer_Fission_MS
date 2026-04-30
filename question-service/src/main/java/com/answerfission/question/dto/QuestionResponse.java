package com.answerfission.question.dto;

import java.time.Instant;

public record QuestionResponse(
        Long id,
        String title,
        String body,
        Long authorId,
        String tags,
        Instant createdAt,
        Instant updatedAt
) {}
