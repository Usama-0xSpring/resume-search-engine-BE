package com.example.resumeanalyzer;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.resumeanalyzer.config.AiProperties;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:google-genai-profile-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.ai.google.genai.api-key=test-google-api-key",
        "spring.ai.google.genai.embedding.api-key=test-google-api-key"
})
@ActiveProfiles("google-genai")
class GoogleGenAiProfileConfigurationTest {

    @Autowired
    private AiProperties aiProperties;

    @Autowired(required = false)
    private ChatModel chatModel;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    @Test
    void shouldActivateGoogleGenAiProfileAndCreateAiBeans() {
        assertThat(this.aiProperties.getProvider()).isEqualTo("google-genai");
        assertThat(this.aiProperties.getModelName()).isNotBlank();
        assertThat(this.aiProperties.getEmbeddingModelName()).isNotBlank();
        assertThat(this.chatModel).isNotNull();
        assertThat(this.embeddingModel).isNotNull();
    }
}
