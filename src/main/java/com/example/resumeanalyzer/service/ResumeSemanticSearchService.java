package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.ResumeSearchProperties;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.dto.ResumeSearchRequest;
import com.example.resumeanalyzer.dto.ResumeSearchResponse;
import com.example.resumeanalyzer.dto.ResumeSearchResultView;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.repository.ResumeSearchIndexRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeSemanticSearchService
{
    private final ResumeSearchIndexRepository resumeSearchIndexRepository;
    private final ResumeSearchProfileService  resumeSearchProfileService;
    private final ResumeSearchSummaryService  resumeSearchSummaryService;
    private final ResumeSearchProperties      searchProperties;
    private final ResumeSearchVectorStoreService vectorStoreService;

    @Transactional(readOnly = true)
    public ResumeSearchResponse search(ResumeSearchRequest request)
    {
        String query = normalizeQuery(request.query());
        int topK = resolveTopK(request.topK());
        double minScore = resolveMinScore(request.minScore());

        if (!this.vectorStoreService.isEnabled())
        {
            throw new ResumeProcessingException(
                "Resume search now uses PGVector. Enable the pgvector configuration and re-index resumes before searching.");
        }

        long totalIndexedResumes = this.resumeSearchIndexRepository.countDistinctResumeDocumentIds();
        if (totalIndexedResumes == 0)
        {
            throw new ResumeProcessingException("No resumes are indexed for semantic search. Run the index endpoint first.");
        }

        List<ResumeSearchVectorStoreService.VectorSearchMatch> rawMatches = this.vectorStoreService.similaritySearch(
            query,
            Math.max(topK * 5, topK),
            minScore
        );

        Map<java.util.UUID, ResumeSearchVectorStoreService.VectorSearchMatch> bestMatchByResumeId = new LinkedHashMap<>();
        rawMatches.stream()
                  .sorted(Comparator.comparing(ResumeSearchVectorStoreService.VectorSearchMatch::score)
                                    .reversed())
                  .forEach(match -> bestMatchByResumeId.putIfAbsent(match.resumeId(), match));

        List<ResumeSearchResultView> results = bestMatchByResumeId.values()
                                                                  .stream()
                                                                  .limit(topK)
                                                                  .map(candidate -> toResultView(query, candidate))
                                                                  .toList();

        log.info("Completed semantic resume search. query='{}', totalIndexedResumes={}, returnedResults={}",
                 query, totalIndexedResumes, results.size());
        return new ResumeSearchResponse(query, totalIndexedResumes, results.size(), results);
    }

    private ResumeSearchResultView toResultView(
        String query,
        ResumeSearchVectorStoreService.VectorSearchMatch candidate
    )
    {
        ResumeDocument resumeDocument = this.resumeSearchProfileService.loadResumeDocument(candidate.resumeId());
        ResumeSearchProfileService.ResumeProfileSnapshot snapshot = this.resumeSearchProfileService.extractSnapshot(resumeDocument);

        ResumeSearchResultView baseResult = new ResumeSearchResultView(
            resumeDocument.getId(),
            resumeDocument.getOriginalFilename(),
            firstNonBlank(candidate.candidateName(), snapshot.candidateName()),
            candidate.score(),
            preview(candidate.chunkText()),
            firstNonBlank(candidate.skillsSummary(), snapshot.skillsSummary()),
            firstNonBlank(candidate.analysisSummary(), snapshot.analysisSummary()),
            resumeDocument.getCreatedAt()
        );

        String llmSummary = this.resumeSearchSummaryService.summarizeCandidateMatch(query, baseResult, candidate.chunkText())
                                                           .orElse(null);

        return new ResumeSearchResultView(
            baseResult.resumeId(),
            baseResult.fileName(),
            baseResult.candidateName(),
            baseResult.score(),
            baseResult.matchedChunkPreview(),
            baseResult.extractedSkillsSummary(),
            StringUtils.hasText(llmSummary) ? llmSummary : baseResult.analysisSummary(),
            baseResult.uploadedAt()
        );
    }

    private String normalizeQuery(String query)
    {
        if (!StringUtils.hasText(query))
        {
            throw new ResumeProcessingException("Search query must not be empty.");
        }

        return query.trim()
                    .replaceAll("\\s+", " ");
    }

    private int resolveTopK(Integer topK)
    {
        int resolvedTopK = topK == null ? this.searchProperties.getDefaultTopK() : topK;
        if (resolvedTopK <= 0)
        {
            throw new ResumeProcessingException("topK must be greater than zero.");
        }
        return resolvedTopK;
    }

    private double resolveMinScore(Double minScore)
    {
        double resolvedMinScore = minScore == null ? this.searchProperties.getDefaultMinScore() : minScore;
        if (resolvedMinScore < 0.0 || resolvedMinScore > 1.0)
        {
            throw new ResumeProcessingException("minScore must be between 0.0 and 1.0.");
        }
        return resolvedMinScore;
    }

    private String preview(String chunkText)
    {
        String normalized = chunkText.replace("\r", " ")
                                     .replace("\n", " ")
                                     .replaceAll("\\s+", " ")
                                     .trim();
        if (normalized.length() <= 240)
        {
            return normalized;
        }
        return normalized.substring(0, 240) + "...";
    }

    private String firstNonBlank(String preferred, String fallback)
    {
        return StringUtils.hasText(preferred) ? preferred.trim() : StringUtils.hasText(fallback) ? fallback.trim() : null;
    }
}
