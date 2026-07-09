package com.example.springaivectordb7.controller;

import com.example.springaivectordb7.dto.*;
import com.example.springaivectordb7.service.VectorStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vectors")
@RequiredArgsConstructor
public class VectorStoreController {

    private final VectorStoreService vectorStoreService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Map<String, String>>> addDocument(
            @Valid @RequestBody DocumentRequest request) {
        String id = vectorStoreService.addDocument(request);
        return ResponseEntity.ok(ApiResponse.ok("문서 저장 완료", Map.of("id", id)));
    }

    @PostMapping("/add/batch")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addDocuments(
            @Valid @RequestBody List<DocumentRequest> requests) {
        List<String> ids = vectorStoreService.addDocuments(requests);
        return ResponseEntity.ok(ApiResponse.ok(
                requests.size() + "건 저장 완료", Map.of("ids", ids, "count", ids.size())));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<Document>>> search(
            @Valid @RequestBody BodySearchRequest request) {
        List<Document> results = vectorStoreService.search(request);
        return ResponseEntity.ok(ApiResponse.ok(results.size() + "건 검색됨", results));
    }

    @PostMapping("/search/filter")
    public ResponseEntity<ApiResponse<List<Document>>> searchWithFilter(
            @Valid @RequestBody BodySearchRequest request) {
        List<Document> results = vectorStoreService.searchWithFilter(request);
        return ResponseEntity.ok(ApiResponse.ok(results.size() + "건 검색됨", results));
    }

    @PostMapping("/rag")
    public ResponseEntity<ApiResponse<Map<String, Object>>> ragAnswer(
            @Valid @RequestBody RagRequest request) {
        Map<String, Object> result = vectorStoreService.ragAnswer(request);
        return ResponseEntity.ok(ApiResponse.ok("RAG 답변 생성 완료", result));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Map<String, Object>>> listDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = vectorStoreService.listDocuments(page, size);
        return ResponseEntity.ok(ApiResponse.ok("목록 조회 완료", result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable String id) {
        vectorStoreService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("문서 삭제 완료", null));
    }

    @DeleteMapping("/filter")
    public ResponseEntity<ApiResponse<Void>> deleteByFilter(
            @RequestParam String expression) {
        vectorStoreService.deleteByFilter(expression);
        return ResponseEntity.ok(ApiResponse.ok("필터 기반 삭제 완료", null));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = vectorStoreService.getStats();
        return ResponseEntity.ok(ApiResponse.ok("통계 조회 완료", stats));
    }
}