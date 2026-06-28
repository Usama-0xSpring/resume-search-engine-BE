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
public class SpringAiResumeMatcherClient
{
    private final SpringAiModelResolver modelResolver;

    public String requestMatchExplanation(ResumeMatchPromptBuilder.PromptPayload promptPayload)
    {
        ChatModel chatModel = this.modelResolver.resolveChatModel();
        log.debug("Sending resume match prompt to Spring AI chat model.");
        String response = ChatClient.create(chatModel)
                                    .prompt()
                                    .system(promptPayload.systemMessage())
                                    .user(promptPayload.userMessage())
                                    .call()
                                    .content();

        if (!StringUtils.hasText(response))
        {
            throw new ResumeProcessingException("The AI model returned an empty response for the resume match explanation.");
        }

        log.debug("Received resume match response. characters={}", response.length());
        return response;
    }
}
