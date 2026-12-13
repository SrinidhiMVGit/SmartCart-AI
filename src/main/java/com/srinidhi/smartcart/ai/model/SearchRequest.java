package com.srinidhi.smartcart.ai.model;

import jakarta.validation.constraints.NotBlank;

public record SearchRequest(
    @NotBlank String userId,
    @NotBlank String sessionId,
    @NotBlank String rawQuery
) {}
