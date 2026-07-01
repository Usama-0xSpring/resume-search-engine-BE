package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.PgVectorProperties;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.domain.ResumeSearchIndex;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeSearchVectorStoreService
{
    private static final String RESUME_ID       = "resumeId";
    private static final String CHUNK_INDEX     = "chunkIndex";
    private static final String FILE_NAME       = "fileName";
    private static final String CANDIDATE_NAME  = "candidateName";
    private static final String SKILLS_SUMMARY  = "skillsSummary";
    private static final String ANALYSIS_SUMMARY = "analysisSummary";

    private final ObjectProvider<VectorStore> resumeSearchVectorStoreProvider;
    private final PgVectorProperties          pgVectorProperties;

    public List<ResumeSearchIndex> createVectorDocuments(
        ResumeDocument resumeDocument,
        ResumeSearchProfileService.ResumeProfileSnapshot snapshot,
        List<String> chunks,
        String embeddingModelName
    )
    {
        VectorStore vectorStore = requireVectorStore();
        List<Document> documents = new ArrayList<>();
        List<ResumeSearchIndex> indexRecords = new ArrayList<>();

        for (int index = 0; index < chunks.size(); index++)
        {
            String chunkText = chunks.get(index);
            String vectorDocumentId = UUID.randomUUID()
                                          .toString();

            Map<String, Object> metadata = new LinkedHashMap<>();
            metadata.put(RESUME_ID, resumeDocument.getId()
                                                  .toString());
            metadata.put(CHUNK_INDEX, index);
            metadata.put(FILE_NAME, resumeDocument.getOriginalFilename());
            metadata.put(CANDIDATE_NAME, snapshot.candidateName());
            metadata.put(SKILLS_SUMMARY, snapshot.skillsSummary());
            metadata.put(ANALYSIS_SUMMARY, snapshot.analysisSummary());

            documents.add(new Document(vectorDocumentId, chunkText, metadata));

            ResumeSearchIndex indexRecord = new ResumeSearchIndex();
            indexRecord.setResumeDocument(resumeDocument);
            indexRecord.setChunkIndex(index);
            indexRecord.setChunkText(chunkText);
            indexRecord.setVectorDocumentId(vectorDocumentId);
            indexRecord.setEmbeddingModelName(embeddingModelName);
            indexRecord.setSourceFileName(resumeDocument.getOriginalFilename());
            indexRecord.setCandidateName(snapshot.candidateName());
            indexRecord.setSkillsSummary(snapshot.skillsSummary());
            indexRecords.add(indexRecord);
        }

        vectorStore.add(documents);
        log.info("Stored resume chunks in PGVector. resumeId={}, chunkCount={}, table={}",
                 resumeDocument.getId(), documents.size(), this.pgVectorProperties.getTableName());
        return indexRecords;
    }

    public void deleteDocuments(List<String> vectorDocumentIds)
    {
        if (vectorDocumentIds.isEmpty())
        {
            return;
        }

        requireVectorStore().delete(vectorDocumentIds);
        log.info("Deleted vector documents from PGVector. documentCount={}", vectorDocumentIds.size());
    }

    public List<VectorSearchMatch> similaritySearch(String query, int topK, double minScore)
    {
        List<Document> documents = requireVectorStore().similaritySearch(
            SearchRequest.builder()
                         .query(query)
                         .topK(topK)
                         .similarityThreshold(minScore)
                         .build()
        );

        if (documents == null || documents.isEmpty())
        {
            return List.of();
        }

        List<VectorSearchMatch> matches = new ArrayList<>(documents.size());
        for (Document document : documents)
        {
            Map<String, Object> metadata = document.getMetadata();
            String resumeIdValue = stringify(metadata.get(RESUME_ID));
            if (!StringUtils.hasText(resumeIdValue))
            {
                log.warn("Skipping PGVector document without resumeId metadata. documentId={}", document.getId());
                continue;
            }

            matches.add(new VectorSearchMatch(
                UUID.fromString(resumeIdValue),
                document.getId(),
                document.getText(),
                stringify(metadata.get(FILE_NAME)),
                stringify(metadata.get(CANDIDATE_NAME)),
                stringify(metadata.get(SKILLS_SUMMARY)),
                stringify(metadata.get(ANALYSIS_SUMMARY)),
                document.getScore() == null ? 0.0 : document.getScore()
            ));
        }
        return matches;
    }

    public boolean isEnabled()
    {
        return this.pgVectorProperties.isEnabled();
    }

    private VectorStore requireVectorStore()
    {
        VectorStore vectorStore = this.resumeSearchVectorStoreProvider.getIfAvailable();
        if (vectorStore != null)
        {
            return vectorStore;
        }

        if (this.pgVectorProperties.isEnabled())
        {
            throw new ResumeProcessingException(
                "PGVector is enabled but the vector store could not be created. Verify PostgreSQL, pgvector extension, and connection settings.");
        }

        throw new ResumeProcessingException(
            "PGVector search is not enabled. Activate the pgvector configuration before using resume search.");
    }

    private String stringify(Object value)
    {
        return value == null ? null : String.valueOf(value);
    }

    public record VectorSearchMatch(
        UUID resumeId,
        String vectorDocumentId,
        String chunkText,
        String fileName,
        String candidateName,
        String skillsSummary,
        String analysisSummary,
        double score
    )
    {
    }
}
