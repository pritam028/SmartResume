package com.example.smartresume.controller;

import com.example.smartresume.dto.AnalysisRequest;
import com.example.smartresume.model.ResumeAnalysis;
import com.example.smartresume.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resume")
@CrossOrigin(origins = "*")
public class ResumeController {

    private final ResumeService service;

    public ResumeController(ResumeService service) {
        this.service = service;
    }

    @PostMapping("/analyze")
    public ResponseEntity<ResumeAnalysis> analyze(@RequestBody AnalysisRequest request) {
        ResumeAnalysis result = service.analyzeResume(request.getResumeText(), request.getJobDescription());
        return ResponseEntity.ok(result);
    }
}