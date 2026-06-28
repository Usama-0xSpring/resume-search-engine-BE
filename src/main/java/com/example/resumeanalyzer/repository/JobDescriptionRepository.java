package com.example.resumeanalyzer.repository;

import com.example.resumeanalyzer.domain.JobDescription;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobDescriptionRepository extends JpaRepository<JobDescription, UUID>
{
    List<JobDescription> findAllByOrderByCreatedAtDesc();
}

