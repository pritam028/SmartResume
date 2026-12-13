package com.example.smartresume.service;

import com.example.smartresume.model.ResumeAnalysis;
import com.example.smartresume.repository.ResumeAnalysisRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ResumeService {

    private final ResumeAnalysisRepository repository;
    private final RestTemplate restTemplate;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    public ResumeService(ResumeAnalysisRepository repository) {
        this.repository = repository;
        this.restTemplate = new RestTemplate();
    }

    public ResumeAnalysis analyzeResume(String resumeText, String jobDescription) {
        String prompt = "You are an expert HR and ATS system scanner. Analyze the given Resume against the Job Description.\n\n" +
                "PROVIDE OUTPUT IN THIS EXACT FORMAT:\n" +
                "1. ATS Match Percentage (e.g., 82%)\n" +
                "2. Missing Keywords & Technical Skills\n" +
                "3. Key Strengths of Candidate\n" +
                "4. 3 Actionable Suggestions to Improve Resume\n" +
                "5. Top 5 Technical Interview Questions based on JD\n\n" +
                "RESUME:\n" + resumeText + "\n\n" +
                "JOB DESCRIPTION:\n" + jobDescription;

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "llama-3.3-70b-versatile");

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));
        requestBody.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, entity, Map.class);
        
        String aiFeedback = "Analysis Failed";
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            aiFeedback = (String) message.get("content");
        }

        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setResumeText(resumeText);
        analysis.setJobDescription(jobDescription);
        analysis.setAiFeedback(aiFeedback);
        analysis.setCreatedAt(LocalDateTime.now());

        return repository.save(analysis);
    }
}