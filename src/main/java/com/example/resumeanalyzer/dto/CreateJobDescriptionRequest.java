package com.example.resumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateJobDescriptionRequest(
    @NotBlank(message = "Job title is required.")
    String title,
    @NotBlank(message = "Job description text is required.")
    String descriptionText,
    String requiredSkillsText,
    String sourceType
)
{
}

