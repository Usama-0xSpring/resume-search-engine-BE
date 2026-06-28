package com.example.resumeanalyzer.service.extractor;

import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

@Component
public class DocxResumeTextExtractor implements ResumeTextExtractor
{
    @Override
    public boolean supports(String extension)
    {
        return "docx".equalsIgnoreCase(extension);
    }

    @Override
    public String extractText(Path filePath)
    {
        try (InputStream inputStream = Files.newInputStream(filePath);
             XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document))
        {
            return extractor.getText();
        }
        catch (IOException exception)
        {
            throw new ResumeProcessingException("Could not extract text from DOCX resume.", exception);
        }
    }
}

