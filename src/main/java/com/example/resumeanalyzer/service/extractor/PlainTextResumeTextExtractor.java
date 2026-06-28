package com.example.resumeanalyzer.service.extractor;

import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.stereotype.Component;

@Component
public class PlainTextResumeTextExtractor implements ResumeTextExtractor
{
    @Override
    public boolean supports(String extension)
    {
        return "txt".equalsIgnoreCase(extension);
    }

    @Override
    public String extractText(Path filePath)
    {
        try
        {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        }
        catch (IOException exception)
        {
            throw new ResumeProcessingException("Could not extract text from TXT resume.", exception);
        }
    }
}

