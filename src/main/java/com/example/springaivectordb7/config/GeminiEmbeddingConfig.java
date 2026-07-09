package com.example.springaivectordb7.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.google.genai.embedding.GoogleGenAiEmbeddingConnectionDetails;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingModel;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions.TaskType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * Gemini 임베딩 모델을 명시적으로 등록합니다.
 *
 * Spring AI 2.0 정식 버전에서도 Google GenAI Embedding 기본값이 text-embedding-004입니다.
 * 일부 Gemini API v1beta 환경에서 text-embedding-004가 embedContent로 404를 반환할 수 있으므로,
 * 이 예제에서는 Google Gemini API 문서 기준의 text-only 임베딩 모델인 gemini-embedding-001을 기본값으로 사용합니다.
 *
 * application.yaml 또는 환경변수로 다음 값을 바꿀 수 있습니다.
 * - GEMINI_EMBEDDING_MODEL
 * - GEMINI_EMBEDDING_DIMENSIONS
 */
@Configuration
public class GeminiEmbeddingConfig {

    private static final String DEFAULT_EMBEDDING_MODEL = "gemini-embedding-001";
    private static final int DEFAULT_EMBEDDING_DIMENSIONS = 768;

    @Bean
    @Primary
    public EmbeddingModel geminiEmbeddingModel(Environment environment) {
        String apiKey = firstText(
                environment.getProperty("spring.ai.google.genai.embedding.api-key"),
                environment.getProperty("spring.ai.google.genai.api-key"),
                System.getenv("GEMINI_API_KEY"),
                System.getenv("GOOGLE_API_KEY")
        );

        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("GEMINI_API_KEY 또는 GOOGLE_API_KEY 환경변수가 필요합니다.");
        }

        String model = environment.getProperty(
                "spring.ai.google.genai.embedding.text.model",
                DEFAULT_EMBEDDING_MODEL
        );
        Integer dimensions = environment.getProperty(
                "spring.ai.google.genai.embedding.text.dimensions",
                Integer.class,
                DEFAULT_EMBEDDING_DIMENSIONS
        );

        GoogleGenAiEmbeddingConnectionDetails connectionDetails = GoogleGenAiEmbeddingConnectionDetails.builder()
                .apiKey(apiKey)
                .build();

        GoogleGenAiTextEmbeddingOptions options = GoogleGenAiTextEmbeddingOptions.builder()
                .model(model)
                .dimensions(dimensions)
                .taskType(TaskType.RETRIEVAL_DOCUMENT)
                .build();

        return new GoogleGenAiTextEmbeddingModel(connectionDetails, options);
    }

    private static String firstText(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }
}
