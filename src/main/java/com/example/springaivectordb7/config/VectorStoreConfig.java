package com.example.springaivectordb7.config;

import org.springframework.context.annotation.Configuration;

/**
 * PgVectorStore는 spring-ai-starter-vector-store-pgvector 의존성과 application.yaml 설정으로 자동 구성됩니다.
 *
 * Spring AI 2.0에서 Vector Store 스키마 자동 생성은 기본값이 false입니다.
 * 이 예제는 application.yaml에서 initialize-schema: true를 명시합니다.
 */
@Configuration
public class VectorStoreConfig {
}
