# 문제 해결

## 1. `models/text-embedding-004 is not found` 404 오류

증상:

```text
com.google.genai.errors.ClientException: 404 . models/text-embedding-004 is not found for API version v1beta,
or is not supported for embedContent
```

원인:

Spring AI Google GenAI Embedding 자동 설정의 기본 모델이 `text-embedding-004`로 동작할 수 있습니다. 일부 Gemini API 환경에서는 이 모델이 `embedContent` 호출에서 404를 반환할 수 있습니다.

수정:

이 프로젝트는 다음 두 곳에서 `gemini-embedding-001`을 명시합니다.

```yaml
spring.ai.google.genai.embedding.text.model: gemini-embedding-001
spring.ai.google.genai.embedding.text.dimensions: 768
spring.ai.vectorstore.pgvector.dimensions: 768
```

그리고 `GeminiEmbeddingConfig`에서 `EmbeddingModel` Bean을 직접 등록해 자동 설정이 다른 모델로 돌아가는 문제를 막았습니다.

## 2. `expected 768 dimensions, not 1536` 오류

원인:

기존 `vector_store` 테이블이 OpenAI 임베딩용 `vector(1536)`으로 생성되어 있는데, Gemini 임베딩 768차원 벡터를 넣으려는 경우입니다.

확인 SQL:

```sql
SELECT attname, format_type(atttypid, atttypmod)
FROM pg_attribute
WHERE attrelid = 'vector_store'::regclass
  AND attname = 'embedding';
```

해결 방법 1: 프로필로 1회 초기화

```bash
./gradlew bootRun --args='--spring.profiles.active=reset-vector-table'
```

해결 방법 2: SQL로 직접 삭제

```sql
DROP TABLE IF EXISTS vector_store;
```

그 다음 일반 실행으로 재시작하세요.

## 3. DB 접속 오류

먼저 Docker 컨테이너를 확인하세요.

```bash
docker compose ps
```

실행되지 않았다면 다음 명령을 실행합니다.

```bash
docker compose up -d
```

기본 DB 정보:

```text
url      = jdbc:postgresql://localhost:5432/edudb
username = edu
password = 1234
```

## 4. JDK 버전 오류

이 프로젝트는 Gradle toolchain을 JDK 25로 지정합니다.

```gradle
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
```

JDK 25가 설치되어 있지 않으면 IntelliJ Project SDK와 Gradle JVM을 JDK 25로 설정하세요.
