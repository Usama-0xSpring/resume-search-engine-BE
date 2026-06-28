package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.dto.ResumeAnalysisView;
import com.example.resumeanalyzer.service.ResumeAnalysisService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resumes/{resumeId}/analysis")
public class AnalysisController
{
    private final ResumeAnalysisService resumeAnalysisService;

    @PostMapping
    public ResponseEntity<ResumeAnalysisView> analyzeResume(@PathVariable UUID resumeId)
    {
        log.info("Received resume analysis request. resumeId={}", resumeId);
        ResumeAnalysisView analysis = this.resumeAnalysisService.analyzeResume(resumeId);
        log.info("Resume analysis completed. resumeId={}, analysisId={}", resumeId, analysis.analysisId());
        return ResponseEntity.ok(analysis);
    }

    @GetMapping("/latest")
    public ResumeAnalysisView getLatestAnalysis(@PathVariable UUID resumeId)
    {
        log.info("Fetching latest resume analysis. resumeId={}", resumeId);
        return this.resumeAnalysisService.getLatestAnalysis(resumeId);
    }
}
