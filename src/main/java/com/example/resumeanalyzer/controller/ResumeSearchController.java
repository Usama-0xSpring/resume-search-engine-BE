package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.dto.ResumeSearchIndexBatchResult;
import com.example.resumeanalyzer.dto.ResumeSearchIndexStatusView;
import com.example.resumeanalyzer.dto.ResumeSearchRequest;
import com.example.resumeanalyzer.dto.ResumeSearchResponse;
import com.example.resumeanalyzer.service.ResumeSearchIndexService;
import com.example.resumeanalyzer.service.ResumeSemanticSearchService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume-search")
public class ResumeSearchController
{
    private final ResumeSearchIndexService  resumeSearchIndexService;
    private final ResumeSemanticSearchService resumeSemanticSearchService;

    @PostMapping("/index/{resumeId}")
    public ResponseEntity<ResumeSearchIndexStatusView> indexResume(
        @PathVariable UUID resumeId,
        @RequestParam(defaultValue = "false") boolean forceReindex
    )
    {
        log.info("Received resume search indexing request. resumeId={}, forceReindex={}", resumeId, forceReindex);
        return ResponseEntity.ok(this.resumeSearchIndexService.indexResume(resumeId, forceReindex));
    }

    @PostMapping("/index-all")
    public ResponseEntity<ResumeSearchIndexBatchResult> indexAll(
        @RequestParam(defaultValue = "false") boolean forceReindex
    )
    {
        log.info("Received resume search batch indexing request. forceReindex={}", forceReindex);
        return ResponseEntity.ok(this.resumeSearchIndexService.indexAll(forceReindex));
    }

    @DeleteMapping("/index/{resumeId}")
    public ResponseEntity<Void> deleteResumeIndex(@PathVariable UUID resumeId)
    {
        log.info("Received resume search index delete request. resumeId={}", resumeId);
        this.resumeSearchIndexService.deleteIndexForResume(resumeId);
        return ResponseEntity.noContent()
                             .build();
    }

    @GetMapping("/index/{resumeId}/status")
    public ResumeSearchIndexStatusView getIndexStatus(@PathVariable UUID resumeId)
    {
        log.info("Fetching resume search index status. resumeId={}", resumeId);
        return this.resumeSearchIndexService.getIndexStatus(resumeId);
    }

    @PostMapping("/search")
    public ResponseEntity<ResumeSearchResponse> search(@Valid @RequestBody ResumeSearchRequest request)
    {
        log.info("Received semantic resume search request. query='{}', topK={}, minScore={}",
                 request.query(), request.topK(), request.minScore());
        return ResponseEntity.ok(this.resumeSemanticSearchService.search(request));
    }
}
