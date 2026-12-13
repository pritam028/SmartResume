package com.example.smartresume.dto;

import lombok.Data;

@Data
public class AnalysisRequest {
    private String resumeText;
    private String jobDescription;
}
