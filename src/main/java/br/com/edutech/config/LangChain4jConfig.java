package br.com.edutech.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String model;

    @Bean
    public ChatModel chatModel() {
        return OllamaChatModel.builder()
            .baseUrl(ollamaBaseUrl)
            .modelName(model)
            .temperature(0.7)
            .timeout(Duration.ofSeconds(120))
            .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return OllamaEmbeddingModel.builder()
            .baseUrl(ollamaBaseUrl)
            .modelName(model)
            .timeout(Duration.ofSeconds(60))
            .build();
    }

    @Bean
    public StreamingChatModel streamingChatModel() {
        return OllamaStreamingChatModel.builder()
            .baseUrl(ollamaBaseUrl)
            .modelName(model)
            .temperature(0.7)
            .timeout(Duration.ofSeconds(120))
            .build();
    }
}