package com.example.resumeanalyzer.repository;

import com.example.resumeanalyzer.domain.ResumeAnalysisRecord;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysisRecord, UUID>
{
    Optional<ResumeAnalysisRecord> findTopByResumeDocumentIdOrderByCreatedAtDesc(UUID resumeDocumentId);
}

