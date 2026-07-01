package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.AiProperties;
import com.example.resumeanalyzer.config.MatchingProperties;
import com.example.resumeanalyzer.domain.JobDescription;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.integration.llm.SpringAiModelResolver;
import com.example.resumeanalyzer.repository.JobDescriptionRepository;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService
{
    private final SpringAiModelResolver    modelResolver;
    private final ResumeDocumentRepository resumeDocumentRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final ObjectMapper             objectMapper;
    private final AiProperties             aiProperties;
    private final MatchingProperties       matchingProperties;

    @Transactional
    public float[] getOrCreateResumeEmbedding(ResumeDocument resumeDocument)
    {
        validateResumeText(resumeDocument);
        if (hasReusableEmbedding(
            resumeDocument.getEmbeddingJson(),
            resumeDocument.getEmbeddingProvider(),
            resumeDocument.getEmbeddingModelName()))
        {
            log.debug("Reusing stored resume embedding. resumeId={}, provider={}, model={}",
                      resumeDocument.getId(), resumeDocument.getEmbeddingProvider(), resumeDocument.getEmbeddingModelName());
            return readEmbedding(resumeDocument.getEmbeddingJson());
        }

        EmbeddingModel embeddingModel = this.modelResolver.resolveEmbeddingModel();
        float[] embedding = embeddingModel.embed(
            prepareText(resumeDocument.getExtractedText(), this.matchingProperties.getMaxResumeCharactersForEmbedding()));

        // TODO(Usama): Replace JSON-serialized embeddings with PGVector once the project moves beyond small H2-backed datasets.
        resumeDocument.setEmbeddingJson(writeEmbedding(embedding));
        resumeDocument.setEmbeddingProvider(this.aiProperties.getProvider());
        resumeDocument.setEmbeddingModelName(this.aiProperties.getEmbeddingModelName());
        resumeDocument.setEmbeddingUpdatedAt(Instant.now());
        this.resumeDocumentRepository.save(resumeDocument);
        log.info("Generated resume embedding. resumeId={}, provider={}, model={}, dimensions={}",
                 resumeDocument.getId(), this.aiProperties.getProvider(), this.aiProperties.getEmbeddingModelName(), embedding.length);
        return embedding;
    }

    public float[] generateEmbedding(String text, int maxCharacters)
    {
        if (!StringUtils.hasText(text))
        {
            throw new ResumeProcessingException("Cannot generate an embedding for empty text.");
        }

        EmbeddingModel embeddingModel = this.modelResolver.resolveEmbeddingModel();
        float[] embedding = embeddingModel.embed(prepareText(text, maxCharacters));
        log.debug("Generated on-demand embedding. provider={}, model={}, dimensions={}",
                  this.aiProperties.getProvider(), this.aiProperties.getEmbeddingModelName(), embedding.length);
        return embedding;
    }

    public String writeEmbeddingJson(float[] embedding)
    {
        return writeEmbedding(embedding);
    }

    public float[] readEmbeddingJson(String embeddingJson)
    {
        return readEmbedding(embeddingJson);
    }

    @Transactional
    public float[] getOrCreateJobDescriptionEmbedding(JobDescription jobDescription)
    {
        validateJobDescription(jobDescription);
        if (hasReusableEmbedding(
            jobDescription.getEmbeddingJson(),
            jobDescription.getEmbeddingProvider(),
            jobDescription.getEmbeddingModelName()))
        {
            log.debug("Reusing stored job description embedding. jobDescriptionId={}, provider={}, model={}",
                      jobDescription.getId(), jobDescription.getEmbeddingProvider(), jobDescription.getEmbeddingModelName());
            return readEmbedding(jobDescription.getEmbeddingJson());
        }

        EmbeddingModel embeddingModel = this.modelResolver.resolveEmbeddingModel();
        float[] embedding = embeddingModel.embed(prepareText(
            buildJobDescriptionEmbeddingText(jobDescription),
            this.matchingProperties.getMaxJobDescriptionCharactersForEmbedding()));

        // TODO: Replace JSON-serialized embeddings with PGVector once the project moves beyond small H2-backed datasets.
        jobDescription.setEmbeddingJson(writeEmbedding(embedding));
        jobDescription.setEmbeddingProvider(this.aiProperties.getProvider());
        jobDescription.setEmbeddingModelName(this.aiProperties.getEmbeddingModelName());
        jobDescription.setEmbeddingUpdatedAt(Instant.now());
        this.jobDescriptionRepository.save(jobDescription);
        log.info("Generated job description embedding. jobDescriptionId={}, provider={}, model={}, dimensions={}",
                 jobDescription.getId(), this.aiProperties.getProvider(), this.aiProperties.getEmbeddingModelName(), embedding.length);
        return embedding;
    }

    private void validateResumeText(ResumeDocument resumeDocument)
    {
        if (!StringUtils.hasText(resumeDocument.getExtractedText()))
        {
            throw new ResumeProcessingException(
                "Resume " + resumeDocument.getId() + " has no extracted text. Upload a readable resume before matching.");
        }
    }

    private void validateJobDescription(JobDescription jobDescription)
    {
        if (!StringUtils.hasText(jobDescription.getDescriptionText()))
        {
            throw new ResumeProcessingException(
                "Job description " + jobDescription.getId() + " does not contain any text to embed.");
        }
    }

    private boolean hasReusableEmbedding(String embeddingJson, String embeddingProvider, String embeddingModelName)
    {
        return StringUtils.hasText(embeddingJson)
               && this.aiProperties.getProvider()
                                   .equalsIgnoreCase(nullSafe(embeddingProvider))
               && this.aiProperties.getEmbeddingModelName()
                                   .equalsIgnoreCase(nullSafe(embeddingModelName));
    }

    private String writeEmbedding(float[] embedding)
    {
        try
        {
            return this.objectMapper.writeValueAsString(embedding);
        }
        catch (JacksonException exception)
        {
            throw new ResumeProcessingException("Could not serialize the generated embedding vector.", exception);
        }
    }

    private float[] readEmbedding(String embeddingJson)
    {
        try
        {
            return this.objectMapper.readValue(embeddingJson, float[].class);
        }
        catch (JacksonException exception)
        {
            throw new ResumeProcessingException("Could not read the stored embedding vector.", exception);
        }
    }

    private String buildJobDescriptionEmbeddingText(JobDescription jobDescription)
    {
        return """
            Job title: %s
            
            Job description:
            %s
            
            Required skills:
            %s
            """.formatted(
                   nullSafe(jobDescription.getTitle()),
                   nullSafe(jobDescription.getDescriptionText()),
                   nullSafe(jobDescription.getRequiredSkillsText())
               )
               .trim();
    }

    private String prepareText(String text, int maxCharacters)
    {
        String normalized = text
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .replaceAll("[\\t\\x0B\\f]+", " ")
            .replaceAll("\\n{3,}", "\n\n")
            .replaceAll(" +", " ")
            .trim();
        if (normalized.length() <= maxCharacters)
        {
            return normalized;
        }
        return normalized.substring(0, maxCharacters) + "\n\n[Text truncated for embeddings.]";
    }

    private String nullSafe(String value)
    {
        return value == null ? "" : value;
    }
}
