package com.example.resumeanalyzer.dto;

import java.time.Instant;
import java.util.UUID;

public record ResumeSearchIndexStatusView(
    UUID resumeId,
    boolean indexed,
    long chunkCount,
    String embeddingModelName,
    Instant lastIndexedAt
)
{
}
