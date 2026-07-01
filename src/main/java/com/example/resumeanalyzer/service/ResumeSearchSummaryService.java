package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.ResumeSearchProperties;
import com.example.resumeanalyzer.dto.ResumeSearchResultView;
import com.example.resumeanalyzer.integration.llm.SpringAiModelResolver;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeSearchSummaryService
{
    private final ResumeSearchProperties searchProperties;
    private final SpringAiModelResolver  modelResolver;

    public Optional<String> summarizeCandidateMatch(
        String query,
        ResumeSearchResultView result,
        String matchedChunkText
    )
    {
        if (!this.searchProperties.isEnableLlmSummary())
        {
            return Optional.empty();
        }

        try
        {
            ChatModel chatModel = this.modelResolver.resolveChatModel();
            String response = ChatClient.create(chatModel)
                                        .prompt()
                                        .system("""
                                            You are a recruiter assistant.
                                            Write a short, recruiter-friendly match explanation in plain text.
                                            Keep it under 80 words and mention the strongest fit plus any obvious gap.
                                            """)
                                        .user("""
                                            Search query:
                                            %s
                                            
                                            Candidate file:
                                            %s
                                            
                                            Candidate name:
                                            %s
                                            
                                            Search score:
                                            %.4f
                                            
                                            Skills summary:
                                            %s
                                            
                                            Existing analysis summary:
                                            %s
                                            
                                            Best matching resume chunk:
                                            %s
                                            """.formatted(
                                            query,
                                            result.fileName(),
                                            safe(result.candidateName()),
                                            result.score() == null ? 0.0 : result.score(),
                                            safe(result.extractedSkillsSummary()),
                                            safe(result.analysisSummary()),
                                            safe(matchedChunkText)
                                        ))
                                        .call()
                                        .content();

            return StringUtils.hasText(response) ? Optional.of(response.trim()) : Optional.empty();
        }
        catch (RuntimeException exception)
        {
            log.warn("Optional search summary generation failed for resumeId={}", result.resumeId(), exception);
            return Optional.empty();
        }
    }

    private String safe(String value)
    {
        return value == null ? "" : value;
    }
}
