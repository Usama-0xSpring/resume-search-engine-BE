package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.dto.CreateJobDescriptionRequest;
import com.example.resumeanalyzer.dto.JobDescriptionView;
import com.example.resumeanalyzer.service.JobDescriptionService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/job-descriptions")
public class JobDescriptionController
{
    private final JobDescriptionService jobDescriptionService;

    @PostMapping
    public ResponseEntity<JobDescriptionView> createJobDescription(@Valid @RequestBody CreateJobDescriptionRequest request)
    {
        log.info("Creating job description. title='{}', sourceType='{}'", request.title(), request.sourceType());
        JobDescriptionView response = this.jobDescriptionService.createJobDescription(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                                                  .path("/{jobDescriptionId}")
                                                  .buildAndExpand(response.id())
                                                  .toUri();
        log.info("Job description created. jobDescriptionId={}, title='{}'", response.id(), response.title());
        return ResponseEntity.created(location)
                             .body(response);
    }

    @GetMapping
    public List<JobDescriptionView> listJobDescriptions()
    {
        List<JobDescriptionView> jobDescriptions = this.jobDescriptionService.listJobDescriptions();
        log.info("Listing job descriptions. count={}", jobDescriptions.size());
        return jobDescriptions;
    }

    @GetMapping("/{jobDescriptionId}")
    public JobDescriptionView getJobDescription(@PathVariable UUID jobDescriptionId)
    {
        log.info("Fetching job description. jobDescriptionId={}", jobDescriptionId);
        return this.jobDescriptionService.getJobDescription(jobDescriptionId);
    }
}
