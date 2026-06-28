package com.example.resumeanalyzer.dto;

import java.time.Instant;
import java.util.UUID;

public record ResumeAnalysisView(
    UUID analysisId,
    UUID resumeId,
    String provider,
    String modelName,
    Instant analyzedAt,
    ResumeAnalysisResult result
)
{
}

