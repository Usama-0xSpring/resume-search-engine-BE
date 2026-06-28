package com.example.resumeanalyzer.repository;

import com.example.resumeanalyzer.domain.ResumeDocument;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeDocumentRepository extends JpaRepository<ResumeDocument, UUID>
{
    List<ResumeDocument> findAllByOrderByCreatedAtDesc();
}

