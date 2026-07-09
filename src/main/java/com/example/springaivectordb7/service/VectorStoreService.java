package com.example.springaivectordb7.service;

import com.example.springaivectordb7.dto.DocumentRequest;
import com.example.springaivectordb7.dto.RagRequest;
import com.example.springaivectordb7.dto.BodySearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final VectorStore vectorStore;
    private final ChatModel chatModel;
    private final JdbcTemplate jdbcTemplate;
    private final FilterExpressionTextParser filterParser = new FilterExpressionTextParser();

    /** 1. 단건 문서 저장 */
    public String addDocument(DocumentRequest request) {
        Map<String, Object> meta = request.getMetadata() != null
                ? request.getMetadata() : new HashMap<>();
        Document doc = new Document(request.getContent(), meta);
        vectorStore.add(List.of(doc));
        log.info("문서 저장 - id: {}", doc.getId());
        return doc.getId();
    }

    /** 2. 배치 문서 저장 */
    public List<String> addDocuments(List<DocumentRequest> requests) {
        List<Document> docs = requests.stream()
                .map(r -> new Document(r.getContent(),
                        r.getMetadata() != null ? r.getMetadata() : new HashMap<>()))
                .toList();
        vectorStore.add(docs);
        log.info("배치 저장 완료 - {}건", docs.size());
        return docs.stream().map(Document::getId).toList();
    }

    /** 3. 유사도 검색 */
    public List<Document> search(BodySearchRequest request) {
        var searchReq = org.springframework.ai.vectorstore.SearchRequest.builder()
                .query(request.getQuery())
                .topK(request.getTopK())
                .similarityThreshold(request.getSimilarityThreshold())
                .build();
        List<Document> results = vectorStore.similaritySearch(searchReq);
        log.info("검색 결과: {}건", results.size());
        return results;
    }

    /** 4. 메타데이터 필터 + 유사도 검색 */
    public List<Document> searchWithFilter(BodySearchRequest request) {
        var builder = org.springframework.ai.vectorstore.SearchRequest.builder()
                .query(request.getQuery())
                .topK(request.getTopK())
                .similarityThreshold(request.getSimilarityThreshold());

        System.out.println(request.getFilterExpression());
        if (request.getFilterExpression() != null && !request.getFilterExpression().isBlank()) {
            builder.filterExpression(filterParser.parse(request.getFilterExpression()));
        }

        List<Document> results = vectorStore.similaritySearch(builder.build());
        log.info("필터 검색 결과: {}건", results.size());
        return results;
    }

    /** 5. RAG - 검색 결과 기반 AI 답변 */
    public Map<String, Object> ragAnswer(RagRequest request) {
        // 관련 문서 검색
        var searchReq = org.springframework.ai.vectorstore.SearchRequest.builder()
                .query(request.getQuestion())
                .topK(request.getTopK())
                .similarityThreshold(request.getSimilarityThreshold())
                .build();
        List<Document> relevantDocs = vectorStore.similaritySearch(searchReq);

        // 컨텍스트 조합
        String context = relevantDocs.stream()
                .map(Document::getText)
                .reduce("", (a, b) -> a + "\n- " + b);

        // AI 답변 생성
        String prompt = String.format("""
                다음 컨텍스트를 참고하여 질문에 정확하게 답변하세요.
                컨텍스트에 없는 내용은 모른다고 하세요.

                [컨텍스트]
                %s

                [질문]
                %s
                """, context, request.getQuestion());

        String answer = ChatClient.builder(chatModel)
                .build()
                .prompt(prompt)
                .call()
                .content();

        log.info("RAG 답변 생성 - 참조 문서: {}건", relevantDocs.size());
        return Map.of(
                "question", request.getQuestion(),
                "answer", answer,
                "referencedDocuments", relevantDocs.stream()
                        .map(d -> Map.of("id", d.getId(), "content", d.getText()))
                        .toList(),
                "documentCount", relevantDocs.size()
        );
    }

    /** 6. 전체 문서 목록 조회 (페이징) */
    public Map<String, Object> listDocuments(int page, int size) {
        int offset = page * size;
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, content, metadata FROM vector_store ORDER BY id LIMIT ? OFFSET ?",
                size, offset);
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM vector_store", Integer.class);
        return Map.of(
                "documents", rows,
                "page", page, "size", size,
                "total", total != null ? total : 0,
                "totalPages", total != null ? (int) Math.ceil((double) total / size) : 0
        );
    }

    /** 7. ID로 삭제 */
    public void deleteById(String id) {
        vectorStore.delete(List.of(id));
        log.info("🗑️ 삭제 완료 - id: {}", id);
    }

    /** 8. 메타데이터 필터 기반 삭제 */
    public void deleteByFilter(String filterExpression) {
        vectorStore.delete(filterParser.parse(filterExpression));
        log.info("🗑️ 필터 삭제 완료 - filter: {}", filterExpression);
    }

    /** 9. 통계 조회 */
    public Map<String, Object> getStats() {
        Integer docCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM vector_store", Integer.class);
        String tableSize = jdbcTemplate.queryForObject(
                "SELECT pg_size_pretty(pg_total_relation_size('vector_store'))", String.class);
        List<Map<String, Object>> indexes = jdbcTemplate.queryForList(
                "SELECT indexname, indexdef FROM pg_indexes WHERE tablename = 'vector_store'");
        return Map.of(
                "totalDocuments", docCount != null ? docCount : 0,
                "tableSize", tableSize,
                "indexes", indexes
        );
    }
}
