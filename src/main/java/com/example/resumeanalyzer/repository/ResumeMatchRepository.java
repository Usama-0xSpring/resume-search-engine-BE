package com.example.resumeanalyzer.repository;

import com.example.resumeanalyzer.domain.ResumeMatchRecord;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeMatchRepository extends JpaRepository<ResumeMatchRecord, UUID>
{
    List<ResumeMatchRecord> findAllByJobDescriptionIdOrderByCreatedAtDesc(UUID jobDescriptionId);

    List<ResumeMatchRecord> findAllByResumeDocumentIdOrderByCreatedAtDesc(UUID resumeDocumentId);
}
