package com.example.resumeanalyzer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.resumeanalyzer.config.AiProperties;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.domain.ResumeSearchIndex;
import com.example.resumeanalyzer.dto.ResumeSearchIndexStatusView;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import com.example.resumeanalyzer.repository.ResumeSearchIndexRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ResumeSearchIndexServiceTest
{
    @Test
    void shouldSkipReindexWhenChunksAlreadyExistAndForceIsFalse()
    {
        ResumeProcessingService processingService = mock(ResumeProcessingService.class);
        ResumeDocumentRepository resumeDocumentRepository = mock(ResumeDocumentRepository.class);
        ResumeSearchIndexRepository indexRepository = mock(ResumeSearchIndexRepository.class);
        ResumeChunkingService chunkingService = mock(ResumeChunkingService.class);
        ResumeSearchProfileService profileService = mock(ResumeSearchProfileService.class);
        ResumeSearchVectorStoreService vectorStoreService = mock(ResumeSearchVectorStoreService.class);
        AiProperties aiProperties = new AiProperties();
        aiProperties.setEmbeddingModelName("gemini-embedding-001");

        UUID resumeId = UUID.randomUUID();
        ResumeDocument document = new ResumeDocument();
        setField(document, "id", resumeId);
        document.setExtractedText("Java Spring Boot");

        ResumeSearchIndex existingIndex = new ResumeSearchIndex();
        existingIndex.setEmbeddingModelName("gemini-embedding-001");
        setField(existingIndex, "updatedAt", Instant.parse("2026-06-28T08:00:00Z"));

        when(processingService.loadResumeDocument(resumeId)).thenReturn(document);
        when(indexRepository.existsByResumeDocumentIdAndVectorDocumentIdIsNotNull(resumeId)).thenReturn(true);
        when(indexRepository.findAllByResumeDocumentIdAndVectorDocumentIdIsNotNullOrderByChunkIndexAsc(resumeId))
            .thenReturn(List.of(existingIndex));

        ResumeSearchIndexService service = new ResumeSearchIndexService(
            processingService,
            resumeDocumentRepository,
            indexRepository,
            chunkingService,
            profileService,
            vectorStoreService,
            aiProperties
        );

        ResumeSearchIndexStatusView status = service.indexResume(resumeId, false);

        assertThat(status.indexed()).isTrue();
        assertThat(status.chunkCount()).isEqualTo(1);
        verify(chunkingService, never()).chunkResumeText(any());
        verify(vectorStoreService, never()).createVectorDocuments(any(), any(), any(), anyString());
        verify(indexRepository, never()).saveAll(any());
    }

    @Test
    void shouldCreateChunkEmbeddingsDuringReindex()
    {
        ResumeProcessingService processingService = mock(ResumeProcessingService.class);
        ResumeDocumentRepository resumeDocumentRepository = mock(ResumeDocumentRepository.class);
        ResumeSearchIndexRepository indexRepository = mock(ResumeSearchIndexRepository.class);
        ResumeChunkingService chunkingService = mock(ResumeChunkingService.class);
        ResumeSearchProfileService profileService = mock(ResumeSearchProfileService.class);
        ResumeSearchVectorStoreService vectorStoreService = mock(ResumeSearchVectorStoreService.class);
        AiProperties aiProperties = new AiProperties();
        aiProperties.setEmbeddingModelName("gemini-embedding-001");

        UUID resumeId = UUID.randomUUID();
        ResumeDocument document = new ResumeDocument();
        setField(document, "id", resumeId);
        setField(document, "originalFilename", "talha.pdf");
        document.setExtractedText("Java Spring Boot Kafka");

        when(processingService.loadResumeDocument(resumeId)).thenReturn(document);
        when(indexRepository.existsByResumeDocumentIdAndVectorDocumentIdIsNotNull(resumeId)).thenReturn(false);
        when(chunkingService.chunkResumeText(document.getExtractedText())).thenReturn(List.of("chunk one", "chunk two"));
        when(profileService.extractSnapshot(document)).thenReturn(
            new ResumeSearchProfileService.ResumeProfileSnapshot("Talha", "Java, Spring Boot", "Strong backend profile"));
        when(vectorStoreService.createVectorDocuments(any(), any(), any(), anyString())).thenReturn(List.of(
            indexedChunk(document, 0, "chunk one", "vec-1"),
            indexedChunk(document, 1, "chunk two", "vec-2")
        ));
        when(indexRepository.findAllByResumeDocumentIdAndVectorDocumentIdIsNotNullOrderByChunkIndexAsc(resumeId)).thenAnswer(
            invocation ->
        {
            ResumeSearchIndex first = new ResumeSearchIndex();
            first.setEmbeddingModelName("gemini-embedding-001");
            first.setVectorDocumentId("vec-1");
            setField(first, "updatedAt", Instant.parse("2026-06-28T08:00:00Z"));
            ResumeSearchIndex second = new ResumeSearchIndex();
            second.setEmbeddingModelName("gemini-embedding-001");
            second.setVectorDocumentId("vec-2");
            setField(second, "updatedAt", Instant.parse("2026-06-28T08:05:00Z"));
            return List.of(first, second);
        });

        ResumeSearchIndexService service = new ResumeSearchIndexService(
            processingService,
            resumeDocumentRepository,
            indexRepository,
            chunkingService,
            profileService,
            vectorStoreService,
            aiProperties
        );

        ResumeSearchIndexStatusView status = service.indexResume(resumeId, false);

        assertThat(status.indexed()).isTrue();
        assertThat(status.chunkCount()).isEqualTo(2);
        verify(indexRepository).saveAll(any());
        verify(vectorStoreService).createVectorDocuments(any(), any(), any(), anyString());
    }

    private ResumeSearchIndex indexedChunk(ResumeDocument resumeDocument, int chunkIndex, String chunkText, String vectorDocumentId)
    {
        ResumeSearchIndex index = new ResumeSearchIndex();
        index.setResumeDocument(resumeDocument);
        index.setChunkIndex(chunkIndex);
        index.setChunkText(chunkText);
        index.setVectorDocumentId(vectorDocumentId);
        index.setEmbeddingModelName("gemini-embedding-001");
        index.setSourceFileName(resumeDocument.getOriginalFilename());
        return index;
    }

    private void setField(Object target, String fieldName, Object value)
    {
        try
        {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        }
        catch (ReflectiveOperationException exception)
        {
            throw new IllegalStateException(exception);
        }
    }
}
