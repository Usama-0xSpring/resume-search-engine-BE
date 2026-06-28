package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.AnalysisProperties;
import com.example.resumeanalyzer.domain.ResumeDocument;
import com.example.resumeanalyzer.domain.ResumeStatus;
import com.example.resumeanalyzer.dto.ResumeSummaryResponse;
import com.example.resumeanalyzer.exception.ResourceNotFoundException;
import com.example.resumeanalyzer.repository.ResumeDocumentRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeProcessingService
{
    private final FileStorageService       fileStorageService;
    private final TextExtractionService    textExtractionService;
    private final ResumeDocumentRepository resumeDocumentRepository;
    private final AnalysisProperties       analysisProperties;

    @Transactional
    public ResumeSummaryResponse uploadResume(org.springframework.web.multipart.MultipartFile file)
    {
        FileStorageService.StoredFile storedFile = this.fileStorageService.store(file);
        String extractedText = this.textExtractionService.extractText(storedFile.path(), storedFile.extension());
        log.info("Resume file stored and extracted. filename='{}', storedFilename='{}', extractedCharacters={}",
                 storedFile.originalFilename(), storedFile.storedFilename(), extractedText.length());

        ResumeDocument document = new ResumeDocument();
        document.setOriginalFilename(storedFile.originalFilename());
        document.setStoredFilename(storedFile.storedFilename());
        document.setFileExtension(storedFile.extension());
        document.setContentType(storedFile.contentType());
        document.setSizeInBytes(storedFile.sizeInBytes());
        document.setStoragePath(storedFile.path()
                                          .toString());
        document.setExtractedText(extractedText);
        document.setStatus(ResumeStatus.UPLOADED);

        ResumeDocument savedDocument = this.resumeDocumentRepository.save(document);
        log.info("Resume metadata saved. resumeId={}, status={}", savedDocument.getId(), savedDocument.getStatus());
        return toSummary(savedDocument);
    }

    @Transactional(readOnly = true)
    public ResumeSummaryResponse getResume(UUID resumeId)
    {
        ResumeDocument document = this.resumeDocumentRepository.findById(resumeId)
                                                               .orElseThrow(
                                                                   () -> new ResourceNotFoundException("Resume not found for id: " + resumeId));
        log.debug("Loaded resume summary. resumeId={}, status={}", resumeId, document.getStatus());
        return toSummary(document);
    }

    @Transactional(readOnly = true)
    public List<ResumeSummaryResponse> listResumes()
    {
        List<ResumeSummaryResponse> resumes = this.resumeDocumentRepository.findAllByOrderByCreatedAtDesc()
                                                                           .stream()
                                                                           .map(this::toSummary)
                                                                           .toList();
        log.debug("Loaded resume list. count={}", resumes.size());
        return resumes;
    }

    @Transactional(readOnly = true)
    public ResumeDocument loadResumeDocument(UUID resumeId)
    {
        ResumeDocument resumeDocument = this.resumeDocumentRepository.findById(resumeId)
                                                                     .orElseThrow(() -> new ResourceNotFoundException(
                                                                         "Resume not found for id: " + resumeId));
        log.debug("Loaded resume document. resumeId={}, status={}", resumeId, resumeDocument.getStatus());
        return resumeDocument;
    }

    private ResumeSummaryResponse toSummary(ResumeDocument document)
    {
        return new ResumeSummaryResponse(
            document.getId(),
            document.getOriginalFilename(),
            document.getFileExtension(),
            document.getSizeInBytes(),
            document.getStatus(),
            document.getCreatedAt(),
            document.getUpdatedAt(),
            preview(document.getExtractedText())
        );
    }

    private String preview(String extractedText)
    {
        int previewCharacters = this.analysisProperties.getPreviewCharacters();
        if (extractedText.length() <= previewCharacters)
        {
            return extractedText;
        }
        return extractedText.substring(0, previewCharacters) + "...";
    }
}
