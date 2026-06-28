package com.example.resumeanalyzer.integration.llm;

import com.example.resumeanalyzer.config.AiProperties;
import com.example.resumeanalyzer.config.LlmProvider;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringAiModelResolver
{
    private final AiProperties                         aiProperties;
    private final ObjectProvider<OpenAiChatModel>      openAiChatModelProvider;
    private final ObjectProvider<OllamaChatModel>      ollamaChatModelProvider;
    private final ObjectProvider<GoogleGenAiChatModel> googleGenAiChatModelProvider;
    private final ObjectProvider<EmbeddingModel>       embeddingModelProvider;

    public ChatModel resolveChatModel()
    {
        LlmProvider provider = LlmProvider.from(this.aiProperties.getProvider());
        log.debug("Resolving chat model for provider={}", provider);
        return switch (provider)
        {
            case OPENAI -> requireChatModel(this.openAiChatModelProvider.getIfAvailable(),
                                            "OpenAI profile is active, but no OpenAiChatModel bean is available. Check OPENAI_API_KEY.");
            case OLLAMA -> requireChatModel(this.ollamaChatModelProvider.getIfAvailable(),
                                            "Ollama profile is active, but no OllamaChatModel bean is available. Check your Ollama server and chat model config.");
            case GOOGLE_GENAI -> requireChatModel(this.googleGenAiChatModelProvider.getIfAvailable(),
                                                  "Google GenAI profile is active, but no GoogleGenAiChatModel bean is available. Check GOOGLE_API_KEY or GEMINI_API_KEY and the google-genai profile.");
            case NONE -> throw new ResumeProcessingException(missingProviderMessage());
        };
    }

    public EmbeddingModel resolveEmbeddingModel()
    {
        LlmProvider provider = LlmProvider.from(this.aiProperties.getProvider());
        if (provider == LlmProvider.NONE)
        {
            throw new ResumeProcessingException(missingProviderMessage());
        }

        List<EmbeddingModel> embeddingModels = this.embeddingModelProvider.orderedStream()
                                                                          .toList();
        log.debug("Resolving embedding model for provider={}. candidateCount={}", provider, embeddingModels.size());
        if (embeddingModels.size() == 1)
        {
            return embeddingModels.getFirst();
        }
        if (embeddingModels.isEmpty())
        {
            throw new ResumeProcessingException(missingEmbeddingMessage(provider));
        }

        throw new ResumeProcessingException(
            "Multiple embedding models are active at the same time. Check the embedding profile configuration so only one provider is enabled.");
    }

    private ChatModel requireChatModel(ChatModel chatModel, String errorMessage)
    {
        if (chatModel == null)
        {
            throw new ResumeProcessingException(errorMessage);
        }
        return chatModel;
    }

    private String missingEmbeddingMessage(LlmProvider provider)
    {
        return switch (provider)
        {
            case OPENAI ->
                "OpenAI profile is active, but no EmbeddingModel bean is available. Check spring.ai.model.embedding=openai and your OpenAI embedding configuration.";
            case OLLAMA ->
                "Ollama profile is active, but no EmbeddingModel bean is available. Check spring.ai.model.embedding=ollama and the Ollama embedding model configuration.";
            case GOOGLE_GENAI ->
                "Google GenAI profile is active, but no EmbeddingModel bean is available. Check the google-genai embedding starter, GOOGLE_API_KEY or GEMINI_API_KEY, and spring.ai.model.embedding.text=google-genai.";
            case NONE -> "No AI provider is configured.";
        };
    }

    private String missingProviderMessage()
    {
        return "No AI provider is configured. Start the app with one of these profiles: openai, ollama, or google-genai. "
               + "For this project you can use .\\scripts\\run-app.ps1 -Profile google-genai or set SPRING_PROFILES_ACTIVE=google-genai.";
    }
}
