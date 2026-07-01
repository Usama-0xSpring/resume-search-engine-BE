package com.example.resumeanalyzer.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;

public record ResumeSearchRequest(
    String query,
    @Positive Integer topK,
    @DecimalMin("0.0") @DecimalMax("1.0") Double minScore
)
{
}
