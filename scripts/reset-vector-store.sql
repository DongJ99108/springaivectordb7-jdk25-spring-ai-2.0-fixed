-- pgAdmin, DBeaver, psql 등에서 edudb에 접속한 뒤 실행하세요.
-- OpenAI 1536차원 테이블을 Gemini 768차원 테이블로 다시 만들 때 사용합니다.

CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

DROP TABLE IF EXISTS vector_store;
