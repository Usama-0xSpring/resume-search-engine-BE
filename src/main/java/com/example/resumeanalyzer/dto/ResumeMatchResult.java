package com.example.resumeanalyzer.dto;

import java.util.List;

public record ResumeMatchResult(
    List<String> matchedSkills,
    List<String> missingSkills,
    List<String> strengths,
    List<String> weaknesses,
    Double llmScore,
    Double finalScore,
    String summary,
    String explanation
)
{
}

