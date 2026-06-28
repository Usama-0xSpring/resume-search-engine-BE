package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.exception.ResumeProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringAiResumeAnalyzerClient
{
    private final SpringAiModelResolver modelResolver;

    public String requestAnalysis(ResumeAnalysisPromptBuilder.PromptPayload promptPayload)
    {
        ChatModel chatModel = this.modelResolver.resolveChatModel();
        log.debug("Sending resume analysis prompt to Spring AI chat model.");
        String response = ChatClient.create(chatModel)
                                    .prompt()
                                    .system(promptPayload.systemMessage())
                                    .user(promptPayload.userMessage())
                                    .call()
                                    .content();

        if (!StringUtils.hasText(response))
        {
            throw new ResumeProcessingException("The AI model returned an empty response.");
        }

        log.debug("Received resume analysis response. characters={}", response.length());
        return response;
    }
}
