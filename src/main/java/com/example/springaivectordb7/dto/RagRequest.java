package com.example.springaivectordb7.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RagRequest {

    @NotBlank(message = "question은 필수입니다.")
    private String question;

    private int topK = 3;
    private double similarityThreshold = 0.6;
}
