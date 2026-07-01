package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.AiProperties;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.domain.ResumeSearchIndex;
import com.example.resumeanalyzer.dto.ResumeSearchIndexBatchResult;
import com.example.resumeanalyzer.dto.ResumeSearchIndexStatusView;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import com.example.resumeanalyzer.repository.ResumeSearchIndexRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeSearchIndexService
{
    private final ResumeProcessingService    resumeProcessingService;
    private final ResumeDocumentRepository   resumeDocumentRepository;
    private final ResumeSearchIndexRepository resumeSearchIndexRepository;
    private final ResumeChunkingService      resumeChunkingService;
    private final ResumeSearchProfileService resumeSearchProfileService;
    private final ResumeSearchVectorStoreService vectorStoreService;
    private final AiProperties               aiProperties;

    @Transactional
    public ResumeSearchIndexStatusView indexResume(UUID resumeId, boolean forceReindex)
    {
        ResumeDocument resumeDocument = this.resumeProcessingService.loadResumeDocument(resumeId);
        validateExtractedText(resumeDocument);

        if (this.resumeSearchIndexRepository.existsByResumeDocumentIdAndVectorDocumentIdIsNotNull(resumeId) && !forceReindex)
        {
            log.info("Skipping resume search reindex because chunks already exist. resumeId={}", resumeId);
            return getIndexStatus(resumeId);
        }

        if (forceReindex)
        {
            deleteIndexForResume(resumeId);
        }

        List<String> chunks = this.resumeChunkingService.chunkResumeText(resumeDocument.getExtractedText());
        if (chunks.isEmpty())
        {
            throw new ResumeProcessingException(
                "Resume " + resumeId + " could not be indexed because no searchable chunks were produced.");
        }

        ResumeSearchProfileService.ResumeProfileSnapshot snapshot = this.resumeSearchProfileService.extractSnapshot(resumeDocument);
        List<ResumeSearchIndex> indexRecords = this.vectorStoreService.createVectorDocuments(
            resumeDocument,
            snapshot,
            chunks,
            this.aiProperties.getEmbeddingModelName()
        );

        this.resumeSearchIndexRepository.saveAll(indexRecords);
        log.info("Indexed resume for semantic search. resumeId={}, chunkCount={}, model={}",
                 resumeId, indexRecords.size(), this.aiProperties.getEmbeddingModelName());
        return getIndexStatus(resumeId);
    }

    @Transactional
    public ResumeSearchIndexBatchResult indexAll(boolean forceReindex)
    {
        List<ResumeDocument> resumesWithText = this.resumeDocumentRepository.findAllByOrderByCreatedAtDesc()
                                                                            .stream()
                                                                            .filter(resumeDocument -> StringUtils.hasText(
                                                                                resumeDocument.getExtractedText()))
                                                                            .toList();
        if (resumesWithText.isEmpty())
        {
            throw new ResumeProcessingException("No resumes with extracted text are available for search indexing.");
        }

        int indexedResumes = 0;
        for (ResumeDocument resumeDocument : resumesWithText)
        {
            boolean alreadyIndexed = this.resumeSearchIndexRepository.existsByResumeDocumentIdAndVectorDocumentIdIsNotNull(
                resumeDocument.getId());
            if (alreadyIndexed && !forceReindex)
            {
                continue;
            }

            indexResume(resumeDocument.getId(), forceReindex);
            indexedResumes++;
        }

        log.info("Completed resume search batch indexing. totalResumesWithText={}, indexedResumes={}, forceReindex={}",
                 resumesWithText.size(), indexedResumes, forceReindex);
        return new ResumeSearchIndexBatchResult(resumesWithText.size(), indexedResumes, forceReindex);
    }

    @Transactional
    public void deleteIndexForResume(UUID resumeId)
    {
        this.resumeProcessingService.loadResumeDocument(resumeId);
        List<ResumeSearchIndex> indexRecords =
            this.resumeSearchIndexRepository.findAllByResumeDocumentIdAndVectorDocumentIdIsNotNullOrderByChunkIndexAsc(resumeId);
        long chunkCount = indexRecords.size();
        if (chunkCount > 0)
        {
            this.vectorStoreService.deleteDocuments(indexRecords.stream()
                                                               .map(ResumeSearchIndex::getVectorDocumentId)
                                                               .filter(StringUtils::hasText)
                                                               .toList());
            this.resumeSearchIndexRepository.deleteByResumeDocumentId(resumeId);
            log.info("Deleted resume search index. resumeId={}, deletedChunks={}", resumeId, chunkCount);
        }
    }

    @Transactional(readOnly = true)
    public boolean isIndexed(UUID resumeId)
    {
        this.resumeProcessingService.loadResumeDocument(resumeId);
        return this.resumeSearchIndexRepository.existsByResumeDocumentIdAndVectorDocumentIdIsNotNull(resumeId);
    }

    @Transactional(readOnly = true)
    public ResumeSearchIndexStatusView getIndexStatus(UUID resumeId)
    {
        ResumeDocument resumeDocument = this.resumeProcessingService.loadResumeDocument(resumeId);
        List<ResumeSearchIndex> indexRecords = this.resumeSearchIndexRepository
            .findAllByResumeDocumentIdAndVectorDocumentIdIsNotNullOrderByChunkIndexAsc(resumeId);

        String embeddingModelName = indexRecords.isEmpty() ? null : indexRecords.getFirst()
                                                                           .getEmbeddingModelName();
        java.time.Instant lastIndexedAt = indexRecords.isEmpty() ? null : indexRecords.getLast()
                                                                                .getUpdatedAt();

        return new ResumeSearchIndexStatusView(
            resumeDocument.getId(),
            !indexRecords.isEmpty(),
            indexRecords.size(),
            embeddingModelName,
            lastIndexedAt
        );
    }

    private void validateExtractedText(ResumeDocument resumeDocument)
    {
        if (!StringUtils.hasText(resumeDocument.getExtractedText()))
        {
            throw new ResumeProcessingException(
                "Resume " + resumeDocument.getId() + " has no extracted text. Upload a readable resume before indexing.");
        }
    }
}
