# springaivectordb7 - JDK 25 + Spring AI 2.0 + Gemini + PGvector

> **Spring Boot 4.0.6** | **Spring AI 2.0.0** | **JDK 25** | **Gradle 9.3.1** | **Gemini + PostgreSQL pgvector**

PostgreSQL `pgvector`를 Vector DB로 사용하고, Google Gemini 임베딩 모델로 문서를 벡터화한 뒤 유사도 검색과 RAG 답변을 제공하는 Spring AI 2.0 예제입니다.

## 수정 내용

| 구분 | 기존 | 수정 후 |
|---|---|---|
| JDK | 21 | 25 |
| Spring Boot | 4.0.3 | 4.0.6 |
| Spring AI | 2.0.0-M2 | 2.0.0 정식 |
| Vector Store Advisor | `spring-ai-advisors-vector-store` | `spring-ai-vector-store-advisor` |
| Gemini 임베딩 | 설정 미적용 시 `text-embedding-004` 호출 가능 | `gemini-embedding-001`, 768차원 명시 Bean 등록 |
| DB 실행 문서 | README와 `application.yaml`의 DB명/계정 불일치 | `compose.yaml` 추가, `edudb / edu / 1234`로 통일 |
| 차원 충돌 | OpenAI 1536차원 테이블 잔존 시 오류 | `reset-vector-table` 프로필 제공 |

## 사전 준비

### 1. JDK 25 설치

Gradle toolchain을 JDK 25로 지정했습니다.

```bash
java -version
```

출력 예:

```text
java version "25"
```

### 2. Gemini API Key 환경변수

Windows PowerShell:

```powershell
$env:GEMINI_API_KEY="본인_Gemini_API_Key"
```

macOS/Linux:

```bash
export GEMINI_API_KEY="본인_Gemini_API_Key"
```

`GOOGLE_API_KEY`도 사용할 수 있지만, 이 예제에서는 `GEMINI_API_KEY`를 권장합니다.

### 3. PostgreSQL + pgvector 실행

프로젝트 루트에서 실행합니다.

```bash
docker compose up -d
```

DB 접속 정보는 `application.yaml`과 동일합니다.

```yaml
DB: edudb
USER: edu
PASSWORD: 1234
PORT: 5432
```

## 실행

```bash
./gradlew bootRun
```

Windows:

```powershell
.\gradlew.bat bootRun
```

## API 테스트

### 문서 저장

```bash
curl -X POST http://localhost:8080/api/vectors/add \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Spring AI는 AI 모델과 Vector DB를 쉽게 연결해 주는 Spring 프로젝트입니다.",
    "metadata": {
      "category": "spring-ai",
      "author": "teacher"
    }
  }'
```

### 유사도 검색

```bash
curl -X POST http://localhost:8080/api/vectors/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Spring에서 벡터 DB를 사용하는 방법",
    "topK": 5,
    "similarityThreshold": 0.5
  }'
```

### 필터 검색

```bash
curl -X POST http://localhost:8080/api/vectors/search/filter \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Spring AI",
    "topK": 5,
    "similarityThreshold": 0.5,
    "filterExpression": "category == 'spring-ai'"
  }'
```

### RAG 답변

```bash
curl -X POST http://localhost:8080/api/vectors/rag \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Spring AI는 무엇을 쉽게 해 주나요?",
    "topK": 3,
    "similarityThreshold": 0.5
  }'
```

## Gemini 임베딩 설정

기본값은 다음과 같습니다.

```yaml
spring:
  ai:
    google:
      genai:
        embedding:
          text:
            model: gemini-embedding-001
            dimensions: 768
```

Spring AI의 Google GenAI 임베딩 자동 설정 기본 모델이 환경에 따라 `text-embedding-004`로 동작할 수 있어, 이 프로젝트는 `GeminiEmbeddingConfig`에서 `EmbeddingModel` Bean을 직접 등록했습니다.

## 기존 vector_store 차원 충돌 해결

OpenAI 임베딩으로 만든 기존 테이블은 보통 `vector(1536)`입니다. 이 프로젝트는 Gemini 임베딩을 768차원으로 사용하므로, 기존 테이블이 남아 있으면 저장 시 차원 오류가 발생할 수 있습니다.

1회만 다음 명령으로 실행하세요.

```bash
./gradlew bootRun --args='--spring.profiles.active=reset-vector-table'
```

Windows:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=reset-vector-table"
```

그 다음부터는 일반 실행으로 돌아가세요.

```bash
./gradlew bootRun
```

## 주요 파일

```text
build.gradle
compose.yaml
src/main/resources/application.yaml
src/main/resources/application-reset-vector-table.yaml
src/main/java/com/example/springaivectordb7/config/GeminiEmbeddingConfig.java
src/main/java/com/example/springaivectordb7/service/VectorStoreService.java
src/main/java/com/example/springaivectordb7/controller/VectorStoreController.java
```
