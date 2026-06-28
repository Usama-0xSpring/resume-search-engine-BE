package com.example.resumeanalyzer.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CandidateRankingView(
    int rank,
    UUID matchId,
    UUID resumeId,
    String resumeFilename,
    Double semanticScore,
    Double llmScore,
    Double finalScore,
    List<String> matchedSkills,
    List<String> missingSkills,
    String summary,
    Instant createdAt
)
{
}
