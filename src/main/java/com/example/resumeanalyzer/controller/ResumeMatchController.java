package com.example.resumeanalyzer.controller;

import com.example.resumeanalyzer.dto.CandidateRankingView;
import com.example.resumeanalyzer.dto.ResumeMatchView;
import com.example.resumeanalyzer.service.ResumeMatchService;
import java.util.List;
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
@RequestMapping("/api")
public class ResumeMatchController
{
    private final ResumeMatchService resumeMatchService;

    @PostMapping("/job-descriptions/{jobDescriptionId}/match/{resumeId}")
    public ResponseEntity<ResumeMatchView> matchResume(
        @PathVariable UUID jobDescriptionId,
        @PathVariable UUID resumeId
    )
    {
        log.info("Matching single resume against job description. jobDescriptionId={}, resumeId={}", jobDescriptionId, resumeId);
        ResumeMatchView matchView = this.resumeMatchService.matchResume(jobDescriptionId, resumeId);
        log.info("Resume matched successfully. matchId={}, jobDescriptionId={}, resumeId={}",
                 matchView.matchId(), jobDescriptionId, resumeId);
        return ResponseEntity.ok(matchView);
    }

    @PostMapping("/job-descriptions/{jobDescriptionId}/match-all")
    public ResponseEntity<List<CandidateRankingView>> matchAllResumes(@PathVariable UUID jobDescriptionId)
    {
        log.info("Matching all resumes against job description. jobDescriptionId={}", jobDescriptionId);
        List<CandidateRankingView> rankings = this.resumeMatchService.matchAllResumes(jobDescriptionId);
        log.info("Completed match-all operation. jobDescriptionId={}, rankedCandidates={}", jobDescriptionId, rankings.size());
        return ResponseEntity.ok(rankings);
    }

    @GetMapping("/job-descriptions/{jobDescriptionId}/matches")
    public List<CandidateRankingView> getRankedMatches(@PathVariable UUID jobDescriptionId)
    {
        List<CandidateRankingView> rankings = this.resumeMatchService.getRankedMatchesForJobDescription(jobDescriptionId);
        log.info("Fetched ranked matches. jobDescriptionId={}, rankedCandidates={}", jobDescriptionId, rankings.size());
        return rankings;
    }

    @GetMapping("/resumes/{resumeId}/matches")
    public List<ResumeMatchView> getResumeMatchHistory(@PathVariable UUID resumeId)
    {
        List<ResumeMatchView> history = this.resumeMatchService.getMatchHistoryForResume(resumeId);
        log.info("Fetched resume match history. resumeId={}, records={}", resumeId, history.size());
        return history;
    }
}
