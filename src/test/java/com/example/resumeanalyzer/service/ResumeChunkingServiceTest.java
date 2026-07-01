package com.example.resumeanalyzer.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.resumeanalyzer.config.ResumeSearchProperties;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResumeChunkingServiceTest
{
    @Test
    void shouldSplitTextIntoOverlappingChunks()
    {
        ResumeSearchProperties properties = new ResumeSearchProperties();
        properties.setChunkSize(12);
        properties.setChunkOverlap(4);
        properties.setMaxIndexCharacters(200);

        ResumeChunkingService chunkingService = new ResumeChunkingService(properties);
        List<String> chunks = chunkingService.chunkResumeText("abcdefghijklmno");

        assertThat(chunks).containsExactly("abcdefghijkl", "ijklmno");
    }

    @Test
    void shouldTrimWhitespaceAndSkipEmptyChunks()
    {
        ResumeSearchProperties properties = new ResumeSearchProperties();
        properties.setChunkSize(100);
        properties.setChunkOverlap(5);
        properties.setMaxIndexCharacters(100);

        ResumeChunkingService chunkingService = new ResumeChunkingService(properties);
        List<String> chunks = chunkingService.chunkResumeText("  Java   Spring Boot \r\n\r\n Kafka   ");

        assertThat(chunks).containsExactly("Java Spring Boot \n\n Kafka");
    }
}
