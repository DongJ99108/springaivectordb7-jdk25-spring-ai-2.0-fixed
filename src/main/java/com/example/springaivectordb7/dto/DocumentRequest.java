package com.example.springaivectordb7.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Map;

@Data
public class DocumentRequest {

    @NotBlank(message = "content는 필수입니다.")
    private String content;

    private Map<String, Object> metadata;
}
