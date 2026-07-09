package com.example.springaivectordb7.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BodySearchRequest {

    @NotBlank(message = "query는 필수입니다.")
    private String query;

    @Min(1)
    private int topK = 5;

    private double similarityThreshold = 0.7;

    /**
     * 메타데이터 필터 표현식 (선택)
     * 예: "category == 'tech' && author == 'admin'"
     */
    private String filterExpression;
}
