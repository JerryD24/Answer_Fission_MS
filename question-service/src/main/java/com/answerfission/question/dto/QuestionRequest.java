package com.answerfission.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuestionRequest(
        @NotBlank @Size(max = 500) String title,
        @NotBlank String body,
        @Size(max = 500) String tags
) {}
