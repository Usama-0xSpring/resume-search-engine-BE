package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.dto.ResumeAnalysisResult;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.repository.ResumeAnalysisRepository;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class ResumeSearchProfileService
{
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final ResumeDocumentRepository resumeDocumentRepository;
    private final ObjectMapper             objectMapper;

    public ResumeDocument loadResumeDocument(UUID resumeId)
    {
        return this.resumeDocumentRepository.findById(resumeId)
                                            .orElseThrow(() -> new ResumeProcessingException(
                                                "Indexed resume " + resumeId + " no longer exists in the application database."));
    }

    public ResumeProfileSnapshot extractSnapshot(ResumeDocument resumeDocument)
    {
        return this.resumeAnalysisRepository.findTopByResumeDocumentIdOrderByCreatedAtDesc(resumeDocument.getId())
                                            .map(record ->
                                            {
                                                ResumeAnalysisResult result = readResult(record.getAnalysisJson());
                                                String candidateName = result.personalInformation() == null
                                                                       ? null
                                                                       : normalizeNullable(result.personalInformation()
                                                                                                 .fullName());
                                                String skillsSummary = buildSkillsSummary(result.skills());
                                                return new ResumeProfileSnapshot(candidateName, skillsSummary, record.getSummary());
                                            })
                                            .orElseGet(() -> new ResumeProfileSnapshot(
                                                null,
                                                null,
                                                null
                                            ));
    }

    private ResumeAnalysisResult readResult(String json)
    {
        try
        {
            return this.objectMapper.readValue(json, ResumeAnalysisResult.class);
        }
        catch (JacksonException exception)
        {
            throw new ResumeProcessingException("Could not read the stored analysis result for resume search.", exception);
        }
    }

    private String buildSkillsSummary(List<String> skills)
    {
        if (skills == null || skills.isEmpty())
        {
            return null;
        }

        return skills.stream()
                     .filter(StringUtils::hasText)
                     .map(String::trim)
                     .limit(12)
                     .reduce((left, right) -> left + ", " + right)
                     .orElse(null);
    }

    private String normalizeNullable(String value)
    {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    public record ResumeProfileSnapshot(
        String candidateName,
        String skillsSummary,
        String analysisSummary
    )
    {
    }
}
