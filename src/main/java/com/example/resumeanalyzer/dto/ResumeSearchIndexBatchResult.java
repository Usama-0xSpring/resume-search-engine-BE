package com.example.resumeanalyzer.dto;

public record ResumeSearchIndexBatchResult(
    int totalResumesWithText,
    int indexedResumes,
    boolean forceReindex
)
{
}
