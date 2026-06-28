package com.example.resumeanalyzer.service.extractor;

import com.example.resumeanalyzer.exception.ResumeProcessingException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfResumeTextExtractor implements ResumeTextExtractor
{
    @Override
    public boolean supports(String extension)
    {
        return "pdf".equalsIgnoreCase(extension);
    }

    @Override
    public String extractText(Path filePath)
    {
        try (PDDocument document = Loader.loadPDF(Files.readAllBytes(filePath)))
        {
            return new PDFTextStripper().getText(document);
        }
        catch (IOException exception)
        {
            throw new ResumeProcessingException("Could not extract text from PDF resume.", exception);
        }
    }
}

