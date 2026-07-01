package com.example.resumeanalyzer.dto;

import java.util.List;

public record ResumeSearchResponse(
    String query,
    long totalIndexedResumes,
    int returnedResults,
    List<ResumeSearchResultView> results
)
{
}
