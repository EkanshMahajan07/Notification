package com.notification.controller;

import com.notification.dto.JobApplicationEvent;
import com.notification.dto.UserRegistrationEvent;
import com.notification.dto.UserRegistrationRequest;
import com.notification.dto.JobApplicationRequest;
import com.notification.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/simple/notifications")
@Slf4j
public class SimpleController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/test-user-registration")
    public ResponseEntity<String> testUserRegistration(@RequestBody UserRegistrationRequest request) {
        try {
            log.info("Received registration request - userEmail: {}, firstName: {}, lastName: {}", 
                    request.getUserEmail(), request.getFirstName(), request.getLastName());
            
            // Validate required email
            if (request.getUserEmail() == null || request.getUserEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: userEmail is required");
            }
            
            // Set defaults if not provided
            if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
                request.setFirstName("John");
            }
            if (request.getLastName() == null || request.getLastName().trim().isEmpty()) {
                request.setLastName("Doe");
            }
            UserRegistrationEvent event = new UserRegistrationEvent();
            event.setUserId(System.currentTimeMillis());
            event.setFirstName(request.getFirstName());
            event.setLastName(request.getLastName());
            event.setEmail(request.getUserEmail());
            event.setPhoneNumber("+91-9876543210");
            event.setRegistrationDate(LocalDateTime.now());
            event.setRegistrationSource("web");
            event.setAddress("123 Main Street");
            event.setCity("Mumbai");
            event.setState("Maharashtra");
            event.setCountry("India");
            event.setJobTitle("Software Engineer");
            event.setExperience("2 years");
            
            emailService.sendUserRegistrationEmail(event);
            
            return ResponseEntity.ok("User registration notification sent! User: " + request.getFirstName() + " " + request.getLastName() + " (" + request.getUserEmail() + ")");
            
        } catch (Exception e) {
            log.error("Failed to send user registration notification: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Failed to send notification: " + e.getMessage());
        }
    }

    @PostMapping("/test-job-application")
    public ResponseEntity<String> testJobApplication(@RequestBody JobApplicationRequest request) {
        try {
            log.info("Received job application request - userEmail: {}, userName: {}, jobTitle: {}, companyName: {}", 
                    request.getUserEmail(), request.getUserName(), request.getJobTitle(), request.getCompanyName());
            
            // Validate required email
            if (request.getUserEmail() == null || request.getUserEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: userEmail is required");
            }
            
            // Set defaults if not provided
            if (request.getUserName() == null || request.getUserName().trim().isEmpty()) {
                request.setUserName("Jane Smith");
            }
            if (request.getJobTitle() == null || request.getJobTitle().trim().isEmpty()) {
                request.setJobTitle("Software Developer");
            }
            if (request.getCompanyName() == null || request.getCompanyName().trim().isEmpty()) {
                request.setCompanyName("Tech Corp");
            }
            JobApplicationEvent event = new JobApplicationEvent();
            event.setApplicationId(System.currentTimeMillis());
            event.setUserId(1L);
            event.setJobId(100L);
            event.setUserEmail(request.getUserEmail());
            event.setUserName(request.getUserName());
            event.setJobTitle(request.getJobTitle());
            event.setCompanyName(request.getCompanyName());
            event.setJobLocation("Bangalore, India");
            event.setJobType("Full-time");
            event.setSalary(80000.0);
            event.setApplicationStatus("APPLIED");
            event.setApplicationDate(LocalDateTime.now());
            event.setCoverLetter("I am very interested in this position...");
            event.setJobDescription("We are looking for a skilled developer...");
            event.setRequiredSkills("Java, Spring Boot, MySQL");
            event.setExperienceRequired("2-4 years");
            
            emailService.sendJobApplicationEmail(event);
            
            return ResponseEntity.ok("Job application notification sent! " + request.getUserName() + " applied for " + request.getJobTitle() + " at " + request.getCompanyName());
            
        } catch (Exception e) {
            log.error("Failed to send job application notification: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Failed to send notification: " + e.getMessage());
        }
    }
}