package com.example.resumeanalyzer.dto;

import java.time.Instant;
import java.util.UUID;

public record ResumeMatchView(
    UUID matchId,
    UUID resumeId,
    String resumeFilename,
    UUID jobDescriptionId,
    String jobDescriptionTitle,
    Double semanticScore,
    String provider,
    String modelName,
    Instant createdAt,
    ResumeMatchResult result
)
{
}

