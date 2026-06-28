package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.AiProperties;
import com.example.resumeanalyzer.domain.JobDescription;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.domain.ResumeMatchRecord;
import com.example.resumeanalyzer.dto.CandidateRankingView;
import com.example.resumeanalyzer.dto.ResumeMatchResult;
import com.example.resumeanalyzer.dto.ResumeMatchView;
import com.example.resumeanalyzer.exception.ResourceNotFoundException;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.integration.llm.ResumeMatchPromptBuilder;
import com.example.resumeanalyzer.integration.llm.ResumeMatchStructuredResponseParser;
import com.example.resumeanalyzer.integration.llm.SpringAiResumeMatcherClient;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import com.example.resumeanalyzer.repository.ResumeMatchRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeMatchService
{
    private final ResumeDocumentRepository            resumeDocumentRepository;
    private final ResumeMatchRepository               resumeMatchRepository;
    private final JobDescriptionService               jobDescriptionService;
    private final EmbeddingService                    embeddingService;
    private final SimilarityService                   similarityService;
    private final ScoreCalculationService             scoreCalculationService;
    private final ResumeMatchPromptBuilder            promptBuilder;
    private final SpringAiResumeMatcherClient         resumeMatcherClient;
    private final ResumeMatchStructuredResponseParser responseParser;
    private final ObjectMapper                        objectMapper;
    private final AiProperties                        aiProperties;

    @Transactional
    public ResumeMatchView matchResume(UUID jobDescriptionId, UUID resumeId)
    {
        JobDescription jobDescription = this.jobDescriptionService.loadJobDescription(jobDescriptionId);
        ResumeDocument resumeDocument = loadResumeDocument(resumeId);
        log.info("Starting single resume match. jobDescriptionId={}, resumeId={}", jobDescriptionId, resumeId);
        return createMatch(jobDescription, resumeDocument);
    }

    @Transactional
    public List<CandidateRankingView> matchAllResumes(UUID jobDescriptionId)
    {
        JobDescription jobDescription = this.jobDescriptionService.loadJobDescription(jobDescriptionId);
        List<ResumeDocument> candidateResumes = this.resumeDocumentRepository.findAllByOrderByCreatedAtDesc()
                                                                             .stream()
                                                                             .filter(resumeDocument -> StringUtils.hasText(
                                                                                 resumeDocument.getExtractedText()))
                                                                             .toList();

        if (candidateResumes.isEmpty())
        {
            throw new ResumeProcessingException(
                "No resumes with extracted text are available to match against this job description.");
        }
        log.info("Starting match-all operation. jobDescriptionId={}, candidateCount={}", jobDescriptionId, candidateResumes.size());

        for (ResumeDocument candidateResume : candidateResumes)
        {
            createMatch(jobDescription, candidateResume);
        }

        return getRankedMatchesForJobDescription(jobDescriptionId);
    }

    @Transactional(readOnly = true)
    public List<CandidateRankingView> getRankedMatchesForJobDescription(UUID jobDescriptionId)
    {
        this.jobDescriptionService.loadJobDescription(jobDescriptionId);

        List<ResumeMatchRecord> records = this.resumeMatchRepository.findAllByJobDescriptionIdOrderByCreatedAtDesc(jobDescriptionId);
        Map<UUID, ResumeMatchRecord> latestRecordByResumeId = new LinkedHashMap<>();
        for (ResumeMatchRecord record : records)
        {
            latestRecordByResumeId.putIfAbsent(record.getResumeDocument()
                                                     .getId(), record);
        }

        List<ResumeMatchRecord> rankedRecords = latestRecordByResumeId.values()
                                                                      .stream()
                                                                      .sorted(Comparator.comparing(ResumeMatchRecord::getFinalScore)
                                                                                        .reversed()
                                                                                        .thenComparing(ResumeMatchRecord::getSemanticScore,
                                                                                                       Comparator.reverseOrder())
                                                                                        .thenComparing(ResumeMatchRecord::getCreatedAt,
                                                                                                       Comparator.reverseOrder()))
                                                                      .toList();

        List<CandidateRankingView> rankedCandidates = new ArrayList<>();
        int rank = 1;
        for (ResumeMatchRecord record : rankedRecords)
        {
            ResumeMatchResult result = readResult(record);
            rankedCandidates.add(new CandidateRankingView(
                rank++,
                record.getId(),
                record.getResumeDocument()
                      .getId(),
                record.getResumeDocument()
                      .getOriginalFilename(),
                record.getSemanticScore(),
                result.llmScore(),
                result.finalScore(),
                result.matchedSkills(),
                result.missingSkills(),
                result.summary(),
                record.getCreatedAt()
            ));
        }
        log.debug("Built ranked candidate list. jobDescriptionId={}, rankedCandidates={}", jobDescriptionId, rankedCandidates.size());
        return rankedCandidates;
    }

    @Transactional(readOnly = true)
    public List<ResumeMatchView> getMatchHistoryForResume(UUID resumeId)
    {
        loadResumeDocument(resumeId);
        List<ResumeMatchView> matchHistory = this.resumeMatchRepository.findAllByResumeDocumentIdOrderByCreatedAtDesc(resumeId)
                                                                       .stream()
                                                                       .map(record -> toView(record, readResult(record)))
                                                                       .toList();
        log.debug("Loaded resume match history. resumeId={}, records={}", resumeId, matchHistory.size());
        return matchHistory;
    }

    private ResumeMatchView createMatch(JobDescription jobDescription, ResumeDocument resumeDocument)
    {
        validateInputs(jobDescription, resumeDocument);
        log.info("Generating match result. jobDescriptionId={}, resumeId={}, provider={}, model={}",
                 jobDescription.getId(), resumeDocument.getId(), this.aiProperties.getProvider(), this.aiProperties.getModelName());

        float[] resumeEmbedding = this.embeddingService.getOrCreateResumeEmbedding(resumeDocument);
        float[] jobDescriptionEmbedding = this.embeddingService.getOrCreateJobDescriptionEmbedding(jobDescription);

        double cosineSimilarity = this.similarityService.cosineSimilarity(resumeEmbedding, jobDescriptionEmbedding);
        double semanticScore = this.scoreCalculationService.semanticScoreFromSimilarity(cosineSimilarity);
        log.debug("Computed semantic score. jobDescriptionId={}, resumeId={}, cosineSimilarity={}, semanticScore={}",
                  jobDescription.getId(), resumeDocument.getId(), cosineSimilarity, semanticScore);

        ResumeMatchPromptBuilder.PromptPayload promptPayload =
            this.promptBuilder.build(resumeDocument, jobDescription, semanticScore);
        ResumeMatchResult parsedResult = requestAndParseMatch(jobDescription, resumeDocument, semanticScore, promptPayload);
        ResumeMatchResult normalizedResult = normalizeResult(parsedResult, semanticScore);

        ResumeMatchRecord record = new ResumeMatchRecord();
        record.setResumeDocument(resumeDocument);
        record.setJobDescription(jobDescription);
        record.setSemanticScore(semanticScore);
        record.setLlmScore(normalizedResult.llmScore());
        record.setFinalScore(normalizedResult.finalScore());
        record.setMatchedSkillsJson(writeStringList(normalizedResult.matchedSkills()));
        record.setMissingSkillsJson(writeStringList(normalizedResult.missingSkills()));
        record.setStrengthsJson(writeStringList(normalizedResult.strengths()));
        record.setWeaknessesJson(writeStringList(normalizedResult.weaknesses()));
        record.setSummary(normalizedResult.summary());
        record.setExplanation(normalizedResult.explanation());
        record.setProvider(this.aiProperties.getProvider());
        record.setModelName(this.aiProperties.getModelName());

        ResumeMatchRecord savedRecord = this.resumeMatchRepository.save(record);
        log.info("Saved resume match result. matchId={}, jobDescriptionId={}, resumeId={}, finalScore={}",
                 savedRecord.getId(), jobDescription.getId(), resumeDocument.getId(), savedRecord.getFinalScore());
        return toView(savedRecord, normalizedResult);
    }

    private ResumeMatchResult requestAndParseMatch(
        JobDescription jobDescription,
        ResumeDocument resumeDocument,
        double semanticScore,
        ResumeMatchPromptBuilder.PromptPayload promptPayload
    )
    {
        String rawResponse = this.resumeMatcherClient.requestMatchExplanation(promptPayload);

        try
        {
            return this.responseParser.parse(rawResponse);
        }
        catch (ResumeProcessingException exception)
        {
            log.warn("Primary resume match parsing failed. Retrying with compact JSON prompt. jobDescriptionId={}, resumeId={}",
                     jobDescription.getId(), resumeDocument.getId());
            ResumeMatchPromptBuilder.PromptPayload retryPrompt = this.promptBuilder.buildCompactRetry(
                resumeDocument,
                jobDescription,
                semanticScore
            );
            String retryResponse = this.resumeMatcherClient.requestMatchExplanation(retryPrompt);
            return this.responseParser.parse(retryResponse);
        }
    }

    private void validateInputs(JobDescription jobDescription, ResumeDocument resumeDocument)
    {
        if (!StringUtils.hasText(resumeDocument.getExtractedText()))
        {
            throw new ResumeProcessingException(
                "Resume " + resumeDocument.getId() + " has no extracted text. Upload a readable resume before matching.");
        }

        if (!StringUtils.hasText(jobDescription.getDescriptionText()))
        {
            throw new ResumeProcessingException(
                "Job description " + jobDescription.getId() + " does not contain any text to match against.");
        }
    }

    private ResumeDocument loadResumeDocument(UUID resumeId)
    {
        return this.resumeDocumentRepository.findById(resumeId)
                                            .orElseThrow(() -> new ResourceNotFoundException("Resume not found for id: " + resumeId));
    }

    private ResumeMatchView toView(ResumeMatchRecord record, ResumeMatchResult result)
    {
        return new ResumeMatchView(
            record.getId(),
            record.getResumeDocument()
                  .getId(),
            record.getResumeDocument()
                  .getOriginalFilename(),
            record.getJobDescription()
                  .getId(),
            record.getJobDescription()
                  .getTitle(),
            record.getSemanticScore(),
            record.getProvider(),
            record.getModelName(),
            record.getCreatedAt(),
            result
        );
    }

    private ResumeMatchResult readResult(ResumeMatchRecord record)
    {
        return new ResumeMatchResult(
            readStringList(record.getMatchedSkillsJson()),
            readStringList(record.getMissingSkillsJson()),
            readStringList(record.getStrengthsJson()),
            readStringList(record.getWeaknessesJson()),
            record.getLlmScore(),
            record.getFinalScore(),
            record.getSummary(),
            record.getExplanation()
        );
    }

    private ResumeMatchResult normalizeResult(ResumeMatchResult parsedResult, double semanticScore)
    {
        List<String> matchedSkills = safeList(parsedResult.matchedSkills());
        List<String> missingSkills = safeList(parsedResult.missingSkills());
        List<String> strengths = safeList(parsedResult.strengths());
        List<String> weaknesses = safeList(parsedResult.weaknesses());
        double llmScore = this.scoreCalculationService.normalizeScore(parsedResult.llmScore(), semanticScore);
        double finalScore = this.scoreCalculationService.resolveFinalScore(semanticScore, llmScore, parsedResult.finalScore());
        String summary = StringUtils.hasText(parsedResult.summary()) ? parsedResult.summary()
                                                                                   .trim() : "No summary returned.";
        String explanation = StringUtils.hasText(parsedResult.explanation())
                             ? parsedResult.explanation()
                                           .trim()
                             : "The model did not return an explanation.";

        return new ResumeMatchResult(
            matchedSkills,
            missingSkills,
            strengths,
            weaknesses,
            llmScore,
            finalScore,
            summary,
            explanation
        );
    }

    private String writeStringList(List<String> values)
    {
        try
        {
            return this.objectMapper.writeValueAsString(values);
        }
        catch (JacksonException exception)
        {
            throw new ResumeProcessingException("Could not serialize the structured resume match list data.", exception);
        }
    }

    private List<String> readStringList(String json)
    {
        try
        {
            String[] values = this.objectMapper.readValue(json, String[].class);
            return Arrays.stream(values)
                         .toList();
        }
        catch (JacksonException exception)
        {
            throw new ResumeProcessingException("Could not read the stored resume match list data.", exception);
        }
    }

    private List<String> safeList(List<String> values)
    {
        if (values == null)
        {
            return List.of();
        }
        return values.stream()
                     .filter(StringUtils::hasText)
                     .map(String::trim)
                     .distinct()
                     .toList();
    }
}
