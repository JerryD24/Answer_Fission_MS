package com.answerfission.answer.dto;

import java.time.Instant;

public record AnswerResponse(
        Long id,
        Long questionId,
        Long authorId,
        String body,
        Instant createdAt,
        Instant updatedAt
) {}
