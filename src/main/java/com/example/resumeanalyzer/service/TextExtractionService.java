package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.service.extractor.ResumeTextExtractor;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class TextExtractionService
{
    private final List<ResumeTextExtractor> extractors;

    public String extractText(Path filePath, String extension)
    {
        ResumeTextExtractor extractor = this.extractors.stream()
                                                       .filter(candidate -> candidate.supports(extension))
                                                       .findFirst()
                                                       .orElseThrow(() -> new ResumeProcessingException(
                                                           "No text extractor found for extension: " + extension));
        log.debug("Using text extractor {} for extension '{}'", extractor.getClass().getSimpleName(), extension);

        String extractedText = normalizeText(extractor.extractText(filePath));
        if (!StringUtils.hasText(extractedText))
        {
            throw new ResumeProcessingException("Text extraction completed, but the resume appears to be empty.");
        }
        log.info("Extracted resume text successfully. path='{}', extension='{}', characters={}",
                 filePath, extension, extractedText.length());
        return extractedText;
    }

    private String normalizeText(String input)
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
