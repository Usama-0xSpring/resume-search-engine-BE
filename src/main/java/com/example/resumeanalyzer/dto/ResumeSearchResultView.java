package com.example.resumeanalyzer.dto;

import java.time.Instant;
import java.util.UUID;

public record ResumeSearchResultView(
    UUID resumeId,
    String fileName,
    String candidateName,
    Double score,
    String matchedChunkPreview,
    String extractedSkillsSummary,
    String analysisSummary,
    Instant uploadedAt
)
{
}
