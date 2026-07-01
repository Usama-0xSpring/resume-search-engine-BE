package com.example.resumeanalyzer.repository;

import com.example.resumeanalyzer.domain.ResumeSearchIndex;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ResumeSearchIndexRepository extends JpaRepository<ResumeSearchIndex, UUID>
{
    List<ResumeSearchIndex> findAllByResumeDocumentIdOrderByChunkIndexAsc(UUID resumeDocumentId);

    boolean existsByResumeDocumentIdAndVectorDocumentIdIsNotNull(UUID resumeDocumentId);

    long countByResumeDocumentId(UUID resumeDocumentId);

    long countByResumeDocumentIdAndVectorDocumentIdIsNotNull(UUID resumeDocumentId);

    void deleteByResumeDocumentId(UUID resumeDocumentId);

    List<ResumeSearchIndex> findAllByResumeDocumentIdAndVectorDocumentIdIsNotNullOrderByChunkIndexAsc(UUID resumeDocumentId);

    @Query("select count(distinct indexRecord.resumeDocument.id) from ResumeSearchIndex indexRecord")
    long countDistinctResumeDocumentIds();
}
