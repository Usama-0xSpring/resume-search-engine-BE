package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.ResumeSearchProperties;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ResumeChunkingService
{
    private final ResumeSearchProperties searchProperties;

    public List<String> chunkResumeText(String extractedResumeText)
    {
        String normalizedText = normalize(extractedResumeText);
        if (!StringUtils.hasText(normalizedText))
        {
            return List.of();
        }

        int maxCharacters = this.searchProperties.getMaxIndexCharacters();
        String searchableText = normalizedText.length() <= maxCharacters
                                ? normalizedText
                                : normalizedText.substring(0, maxCharacters);

        int chunkSize = Math.max(1, this.searchProperties.getChunkSize());
        int chunkOverlap = Math.max(0, this.searchProperties.getChunkOverlap());
        int step = Math.max(1, chunkSize - chunkOverlap);

        List<String> chunks = new ArrayList<>();
        for (int start = 0; start < searchableText.length(); start += step)
        {
            int end = Math.min(start + chunkSize, searchableText.length());
            String chunk = searchableText.substring(start, end).trim();
            if (StringUtils.hasText(chunk))
            {
                chunks.add(chunk);
            }
            if (end >= searchableText.length())
            {
                break;
            }
        }

        return chunks;
    }

    private String normalize(String input)
    {
        if (input == null)
        {
            return "";
        }

        return input
            .replace("\u0000", " ")
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .replaceAll("[\\t\\x0B\\f]+", " ")
            .replaceAll("\\n{3,}", "\n\n")
            .replaceAll(" +", " ")
            .trim();
    }
}
