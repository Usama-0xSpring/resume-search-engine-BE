package com.example.resumeanalyzer.dto;

import java.time.Instant;
import java.util.UUID;

public record JobDescriptionView(
    UUID id,
    String title,
    String descriptionText,
    String requiredSkillsText,
    String sourceType,
    Instant createdAt,
    Instant updatedAt
)
{
}

