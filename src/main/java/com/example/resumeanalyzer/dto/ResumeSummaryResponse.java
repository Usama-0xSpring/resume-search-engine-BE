package com.example.resumeanalyzer.dto;

import com.example.resumeanalyzer.domain.ResumeStatus;
import java.time.Instant;
import java.util.UUID;

public record ResumeSummaryResponse(
    UUID resumeId,
    String originalFilename,
    String fileExtension,
    long sizeInBytes,
    ResumeStatus status,
    Instant createdAt,
    Instant updatedAt,
    String extractedTextPreview
)
{
}

