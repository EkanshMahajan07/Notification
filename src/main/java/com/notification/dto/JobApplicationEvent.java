package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationEvent {
    private Long applicationId;
    private Long userId;
    private Long jobId;
    private String userEmail;
    private String userName;
    private String jobTitle;
    private String companyName;
    private String jobLocation;
    private String jobType; // Full-time, Part-time, Contract, etc.
    private Double salary;
    private String applicationStatus; // APPLIED, UNDER_REVIEW, ACCEPTED, REJECTED
    private LocalDateTime applicationDate;
    private String coverLetter;
    private String resumeUrl;
    
    // Job details for email template
    private String jobDescription;
    private String requiredSkills;
    private String experienceRequired;
}