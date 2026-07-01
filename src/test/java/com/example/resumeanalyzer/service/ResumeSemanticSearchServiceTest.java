package com.example.resumeanalyzer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.resumeanalyzer.config.ResumeSearchProperties;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.dto.ResumeSearchRequest;
import com.example.resumeanalyzer.dto.ResumeSearchResponse;
import com.example.resumeanalyzer.repository.ResumeSearchIndexRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ResumeSemanticSearchServiceTest
{
    @Test
    void shouldReturnTopRankedResumesByBestChunkSimilarity()
    {
        ResumeSearchIndexRepository repository = mock(ResumeSearchIndexRepository.class);
        ResumeSearchProfileService profileService = mock(ResumeSearchProfileService.class);
        ResumeSearchSummaryService summaryService = mock(ResumeSearchSummaryService.class);
        ResumeSearchProperties properties = new ResumeSearchProperties();
        ResumeSearchVectorStoreService vectorStoreService = mock(ResumeSearchVectorStoreService.class);

        ResumeDocument topResume = resumeDocument("java-spring.pdf", Instant.parse("2026-06-27T08:00:00Z"));
        ResumeDocument secondResume = resumeDocument("docker-aws.pdf", Instant.parse("2026-06-26T08:00:00Z"));

        when(repository.countDistinctResumeDocumentIds()).thenReturn(2L);
        when(vectorStoreService.isEnabled()).thenReturn(true);
        when(vectorStoreService.similaritySearch(anyString(), anyInt(), any(Double.class))).thenReturn(List.of(
            new ResumeSearchVectorStoreService.VectorSearchMatch(
                topResume.getId(),
                "vec-1",
                "Strong Spring Boot and Kafka experience",
                topResume.getOriginalFilename(),
                "Talha",
                "Java, Spring Boot, Kafka",
                "Strong backend profile",
                0.97
            ),
            new ResumeSearchVectorStoreService.VectorSearchMatch(
                secondResume.getId(),
                "vec-2",
                "Docker and AWS deployment work",
                secondResume.getOriginalFilename(),
                "Usama",
                "Docker, AWS",
                "Strong infrastructure profile",
                0.81
            )
        ));
        when(profileService.loadResumeDocument(topResume.getId())).thenReturn(topResume);
        when(profileService.loadResumeDocument(secondResume.getId())).thenReturn(secondResume);
        when(profileService.extractSnapshot(topResume)).thenReturn(
            new ResumeSearchProfileService.ResumeProfileSnapshot("Talha", "Java, Spring Boot, Kafka", "Strong backend profile"));
        when(profileService.extractSnapshot(secondResume)).thenReturn(
            new ResumeSearchProfileService.ResumeProfileSnapshot("Usama", "Docker, AWS", "Strong infrastructure profile"));
        when(summaryService.summarizeCandidateMatch(anyString(), any(), anyString())).thenReturn(java.util.Optional.empty());

        ResumeSemanticSearchService service = new ResumeSemanticSearchService(
            repository,
            profileService,
            summaryService,
            properties,
            vectorStoreService
        );

        ResumeSearchResponse response = service.search(new ResumeSearchRequest("Spring Boot Kafka", 5, 0.5));

        assertThat(response.totalIndexedResumes()).isEqualTo(2);
        assertThat(response.returnedResults()).isEqualTo(2);
        assertThat(response.results()).hasSize(2);
        assertThat(response.results().getFirst().resumeId()).isEqualTo(topResume.getId());
        assertThat(response.results().getFirst().candidateName()).isEqualTo("Talha");
        assertThat(response.results().getFirst().matchedChunkPreview()).contains("Spring Boot");
        assertThat(response.results().get(1).resumeId()).isEqualTo(secondResume.getId());
    }

    private ResumeDocument resumeDocument(String fileName, Instant createdAt)
    {
        ResumeDocument document = new ResumeDocument();
        setField(document, "id", UUID.randomUUID());
        setField(document, "originalFilename", fileName);
        setField(document, "createdAt", createdAt);
        setField(document, "updatedAt", createdAt);
        document.setExtractedText("resume text");
        return document;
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
