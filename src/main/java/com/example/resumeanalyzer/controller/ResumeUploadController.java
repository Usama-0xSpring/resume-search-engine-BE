package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.dto.ResumeSummaryResponse;
import com.example.resumeanalyzer.service.ResumeProcessingService;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resumes")
public class ResumeUploadController
{
    private final ResumeProcessingService resumeProcessingService;

    @PostMapping
    public ResponseEntity<ResumeSummaryResponse> uploadResume(@RequestParam("file") MultipartFile file)
    {
        log.info("Received resume upload request. filename='{}', size={} bytes", file.getOriginalFilename(), file.getSize());
        ResumeSummaryResponse response = this.resumeProcessingService.uploadResume(file);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                                                  .path("/{resumeId}")
                                                  .buildAndExpand(response.resumeId())
                                                  .toUri();
        log.info("Resume uploaded successfully. resumeId={}, filename='{}'", response.resumeId(), response.originalFilename());
        return ResponseEntity.created(location)
                             .body(response);
    }

    @GetMapping
    public List<ResumeSummaryResponse> listResumes()
    {
        List<ResumeSummaryResponse> resumes = this.resumeProcessingService.listResumes();
        log.info("Listing resumes. count={}", resumes.size());
        return resumes;
    }

    @GetMapping("/{resumeId}")
    public ResumeSummaryResponse getResume(@PathVariable UUID resumeId)
    {
        log.info("Fetching resume summary. resumeId={}", resumeId);
        return this.resumeProcessingService.getResume(resumeId);
    }
}
