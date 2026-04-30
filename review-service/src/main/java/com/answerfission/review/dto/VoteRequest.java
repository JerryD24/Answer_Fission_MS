package com.answerfission.review.dto;

import com.answerfission.review.model.TargetType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record VoteRequest(
        @NotNull TargetType targetType,
        @NotNull Long targetId,
        @Min(-1) @Max(1) int value
) {}
