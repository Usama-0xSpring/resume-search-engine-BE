package com.example.resumeanalyzer.config;

import java.util.Arrays;

public enum LlmProvider
{
    NONE("none"),
    OPENAI("openai"),
    OLLAMA("ollama"),
    GOOGLE_GENAI("google-genai");
    private final String propertyValue;

    LlmProvider(String propertyValue)
    {
        this.propertyValue = propertyValue;
    }

    public String propertyValue()
    {
        return propertyValue;
    }

    public static LlmProvider from(String value)
    {
        if (value == null || value.isBlank())
        {
            return NONE;
        }

        return Arrays.stream(values())
                     .filter(provider -> provider.propertyValue.equalsIgnoreCase(value.trim()))
                     .findFirst()
                     .orElseThrow(() -> new IllegalArgumentException("Unsupported LLM provider: " + value));
    }
}

