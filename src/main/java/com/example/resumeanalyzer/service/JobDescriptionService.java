package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.domain.JobDescription;
import com.example.resumeanalyzer.dto.CreateJobDescriptionRequest;
import com.example.resumeanalyzer.dto.JobDescriptionView;
import com.example.resumeanalyzer.exception.ResourceNotFoundException;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.repository.JobDescriptionRepository;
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
public class JobDescriptionService
{
    private final JobDescriptionRepository jobDescriptionRepository;

    @Transactional
    public JobDescriptionView createJobDescription(CreateJobDescriptionRequest request)
    {
        String descriptionText = normalize(request.descriptionText());
        if (!StringUtils.hasText(descriptionText))
        {
            throw new ResumeProcessingException("Job description text must not be empty.");
        }

        JobDescription jobDescription = new JobDescription();
        jobDescription.setTitle(normalize(request.title()));
        jobDescription.setDescriptionText(descriptionText);
        jobDescription.setRequiredSkillsText(normalizeNullable(request.requiredSkillsText()));
        jobDescription.setSourceType(resolveSourceType(request.sourceType()));

        JobDescription savedJobDescription = this.jobDescriptionRepository.save(jobDescription);
        log.info("Saved job description. jobDescriptionId={}, title='{}', sourceType='{}'",
                 savedJobDescription.getId(), savedJobDescription.getTitle(), savedJobDescription.getSourceType());
        return toView(savedJobDescription);
    }

    @Transactional(readOnly = true)
    public List<JobDescriptionView> listJobDescriptions()
    {
        List<JobDescriptionView> jobDescriptions = this.jobDescriptionRepository.findAllByOrderByCreatedAtDesc()
                                                                                 .stream()
                                                                                 .map(this::toView)
                                                                                 .toList();
        log.debug("Loaded job descriptions. count={}", jobDescriptions.size());
        return jobDescriptions;
    }

    @Transactional(readOnly = true)
    public JobDescriptionView getJobDescription(UUID jobDescriptionId)
    {
        return toView(loadJobDescription(jobDescriptionId));
    }

    @Transactional(readOnly = true)
    public JobDescription loadJobDescription(UUID jobDescriptionId)
    {
        JobDescription jobDescription = this.jobDescriptionRepository.findById(jobDescriptionId)
                                                                     .orElseThrow(
                                                                         () -> new ResourceNotFoundException(
                                                                             "Job description not found for id: " + jobDescriptionId));
        log.debug("Loaded job description. jobDescriptionId={}, title='{}'", jobDescriptionId, jobDescription.getTitle());
        return jobDescription;
    }

    private JobDescriptionView toView(JobDescription jobDescription)
    {
        return new JobDescriptionView(
            jobDescription.getId(),
            jobDescription.getTitle(),
            jobDescription.getDescriptionText(),
            jobDescription.getRequiredSkillsText(),
            jobDescription.getSourceType(),
            jobDescription.getCreatedAt(),
            jobDescription.getUpdatedAt()
        );
    }

    private String resolveSourceType(String sourceType)
    {
        String normalized = normalizeNullable(sourceType);
        return StringUtils.hasText(normalized) ? normalized.toUpperCase() : "MANUAL";
    }

    private String normalize(String value)
    {
        return value == null ? "" : value.trim();
    }

    private String normalizeNullable(String value)
    {
        String normalized = normalize(value);
        return StringUtils.hasText(normalized) ? normalized : null;
    }
}
