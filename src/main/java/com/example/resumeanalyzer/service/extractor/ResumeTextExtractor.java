package com.example.resumeanalyzer.service.extractor;

import java.nio.file.Path;

public interface ResumeTextExtractor
{
    boolean supports(String extension);

    String extractText(Path filePath);
}

