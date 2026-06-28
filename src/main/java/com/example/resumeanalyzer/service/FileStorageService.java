package com.example.resumeanalyzer.service;

import com.example.resumeanalyzer.config.StorageProperties;
import com.example.resumeanalyzer.exception.ResumeProcessingException;
import com.example.resumeanalyzer.exception.UnsupportedResumeFormatException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class FileStorageService
{
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "docx", "txt");
    private final        Path        storageLocation;

    public FileStorageService(StorageProperties storageProperties)
    {
        try
        {
            this.storageLocation = storageProperties.getLocation()
                                                    .toAbsolutePath()
                                                    .normalize();
            Files.createDirectories(this.storageLocation);
            log.info("Initialized file storage location at {}", this.storageLocation);
        }
        catch (IOException exception)
        {
            throw new ResumeProcessingException("Could not initialize the local storage folder.", exception);
        }
    }

    public StoredFile store(MultipartFile file)
    {
        if (file.isEmpty())
        {
            throw new ResumeProcessingException("Uploaded file is empty.");
        }

        String originalFilename = sanitizeOriginalFilename(file.getOriginalFilename());
        String extension = extractExtension(originalFilename);
        validateExtension(extension);

        String storedFilename = UUID.randomUUID() + "-" + originalFilename.replace(" ", "_");
        Path destination = this.storageLocation.resolve(storedFilename)
                                               .normalize();

        try
        {
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Stored uploaded file. originalFilename='{}', destination='{}'", originalFilename, destination);
        }
        catch (IOException exception)
        {
            throw new ResumeProcessingException("Could not store the uploaded resume.", exception);
        }

        return new StoredFile(
            originalFilename,
            storedFilename,
            extension,
            destination,
            StringUtils.hasText(file.getContentType()) ? file.getContentType() : "application/octet-stream",
            file.getSize()
        );
    }

    public record StoredFile(
        String originalFilename,
        String storedFilename,
        String extension,
        Path path,
        String contentType,
        long sizeInBytes
    )
    {
    }

    private String sanitizeOriginalFilename(String originalFilename)
    {
        String cleaned = StringUtils.cleanPath(originalFilename == null ? "resume.txt" : originalFilename);
        if (!StringUtils.hasText(cleaned))
        {
            throw new ResumeProcessingException("Uploaded file must have a valid filename.");
        }
        return cleaned;
    }

    private String extractExtension(String filename)
    {
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1)
        {
            throw new UnsupportedResumeFormatException("Resume must be one of: PDF, DOCX, or TXT.");
        }
        return filename.substring(index + 1)
                       .toLowerCase(Locale.ROOT);
    }

    private void validateExtension(String extension)
    {
        if (!SUPPORTED_EXTENSIONS.contains(extension))
        {
            throw new UnsupportedResumeFormatException("Unsupported resume format: " + extension + ". Use PDF, DOCX, or TXT.");
        }
    }
}
