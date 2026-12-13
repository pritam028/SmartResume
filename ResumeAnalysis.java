package com.example.smartresume.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analysis")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 4000)
    private String resumeText;

    @Column(length = 4000)
    private String jobDescription;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String aiFeedback;

    private LocalDateTime createdAt;
}