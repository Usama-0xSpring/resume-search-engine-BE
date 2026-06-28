package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.AiProperties;
import com.example.resumeanalyzer.domain.ResumeAnalysisRecord;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.domain.ResumeStatus;
import com.example.resumeanalyzer.dto.ResumeAnalysisResult;
import com.example.resumeanalyzer.dto.ResumeAnalysisView;
import com.example.resumeanalyzer.exception.ResourceNotFoundException;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.integration.llm.ResumeAnalysisPromptBuilder;
import com.example.resumeanalyzer.integration.llm.SpringAiResumeAnalyzerClient;
import com.example.resumeanalyzer.integration.llm.StructuredResponseParser;
import com.example.resumeanalyzer.repository.ResumeAnalysisRepository;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeAnalysisService
{
    private final ResumeDocumentRepository     resumeDocumentRepository;
    private final ResumeAnalysisRepository     resumeAnalysisRepository;
    private final ResumeAnalysisPromptBuilder  promptBuilder;
    private final SpringAiResumeAnalyzerClient resumeAnalyzerClient;
    private final StructuredResponseParser     responseParser;
    private final ObjectMapper                 objectMapper;
    private final AiProperties                 aiProperties;

    @Transactional
    public ResumeAnalysisView analyzeResume(UUID resumeId)
    {
        ResumeDocument document = this.resumeDocumentRepository.findById(resumeId)
                                                               .orElseThrow(
                                                                   () -> new ResourceNotFoundException("Resume not found for id: " + resumeId));
        log.info("Starting resume analysis. resumeId={}, provider={}, model={}",
                 resumeId, this.aiProperties.getProvider(), this.aiProperties.getModelName());

        try
        {
            ResumeAnalysisResult result = requestAndParseAnalysis(document);

            ResumeAnalysisRecord record = new ResumeAnalysisRecord();
            record.setResumeDocument(document);
            record.setProvider(this.aiProperties.getProvider());
            record.setModelName(this.aiProperties.getModelName());
            record.setAnalysisJson(this.objectMapper.writeValueAsString(result));
            record.setOverallScore(result.overallScore() == null ? 0 : result.overallScore());
            record.setSummary(result.summary() == null ? "No summary returned." : result.summary());

            ResumeAnalysisRecord savedRecord = this.resumeAnalysisRepository.save(record);
            document.setStatus(ResumeStatus.ANALYZED);
            this.resumeDocumentRepository.save(document);
            log.info("Resume analysis stored successfully. resumeId={}, analysisId={}, overallScore={}",
                     resumeId, savedRecord.getId(), savedRecord.getOverallScore());

            return toView(savedRecord, result);
        }
        catch (JacksonException exception)
        {
            document.setStatus(ResumeStatus.ANALYSIS_FAILED);
            this.resumeDocumentRepository.save(document);
            log.error("Failed to persist structured analysis result. resumeId={}", resumeId, exception);
            throw new ResumeProcessingException("Could not store the structured analysis result.", exception);
        }
        catch (RuntimeException exception)
        {
            document.setStatus(ResumeStatus.ANALYSIS_FAILED);
            this.resumeDocumentRepository.save(document);
            log.error("Resume analysis failed. resumeId={}", resumeId, exception);
            throw exception;
        }
    }

    private ResumeAnalysisResult requestAndParseAnalysis(ResumeDocument document)
    {
        ResumeAnalysisPromptBuilder.PromptPayload promptPayload = this.promptBuilder.build(document.getExtractedText());
        String rawResponse = this.resumeAnalyzerClient.requestAnalysis(promptPayload);

        try
        {
            return this.responseParser.parse(rawResponse);
        }
        catch (ResumeProcessingException exception)
        {
            log.warn("Primary analysis response parsing failed. Retrying with compact JSON prompt. resumeId={}",
                     document.getId());
            ResumeAnalysisPromptBuilder.PromptPayload retryPrompt = this.promptBuilder.buildCompactRetry(
                document.getExtractedText());
            String retryResponse = this.resumeAnalyzerClient.requestAnalysis(retryPrompt);
            return this.responseParser.parse(retryResponse);
        }
    }

    @Transactional(readOnly = true)
    public ResumeAnalysisView getLatestAnalysis(UUID resumeId)
    {
        ResumeAnalysisRecord record = this.resumeAnalysisRepository.findTopByResumeDocumentIdOrderByCreatedAtDesc(resumeId)
                                                                   .orElseThrow(() -> new ResourceNotFoundException(
                                                                       "No analysis found for resume id: " + resumeId));
        log.debug("Loaded latest resume analysis. resumeId={}, analysisId={}", resumeId, record.getId());
        return toView(record, readResult(record.getAnalysisJson()));
    }

    private ResumeAnalysisView toView(ResumeAnalysisRecord record, ResumeAnalysisResult result)
    {
        return new ResumeAnalysisView(
            record.getId(),
            record.getResumeDocument()
                  .getId(),
            record.getProvider(),
            record.getModelName(),
            record.getCreatedAt(),
            result
        );
    }

    private ResumeAnalysisResult readResult(String json)
    {
        try
        {
            return this.objectMapper.readValue(json, ResumeAnalysisResult.class);
        }
        catch (JacksonException exception)
        {
            throw new ResumeProcessingException("Could not read the stored analysis result.", exception);
        }
    }
}
