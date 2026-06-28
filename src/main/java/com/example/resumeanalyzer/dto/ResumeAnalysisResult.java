package com.example.resumeanalyzer.dto;

import java.util.List;

public record ResumeAnalysisResult(
    PersonalInformation personalInformation,
    List<String> skills,
    List<ExperienceItem> experience,
    List<EducationItem> education,
    List<String> strengths,
    List<String> weaknesses,
    Integer overallScore,
    String summary
)
{
    public record PersonalInformation(
        String fullName,
        String email,
        String phone,
        String location,
        String linkedin,
        String githubOrPortfolio
    )
    {
    }

    public record ExperienceItem(
        String company,
        String role,
        String duration,
        List<String> highlights
    )
    {
    }

    public record EducationItem(
        String institution,
        String degree,
        String year
    )
    {
    }
}

