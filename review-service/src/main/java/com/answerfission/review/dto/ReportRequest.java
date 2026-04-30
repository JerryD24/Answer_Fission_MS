package com.answerfission.review.dto;

import com.answerfission.review.model.TargetType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportRequest(
        @NotNull TargetType targetType,
        @NotNull Long targetId,
        @Size(max = 2000) String reason
) {}
