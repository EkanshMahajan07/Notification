package com.notification.controller;

import com.notification.dto.JobApplicationEvent;
import com.notification.dto.UserRegistrationEvent;
import com.notification.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/test/notifications")
@Slf4j
public class TestNotificationController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/user-registration")
    public ResponseEntity<String> testUserRegistrationEmail(@RequestBody UserRegistrationEvent event) {
        try {
            log.info("Testing user registration email for: {}", event.getEmail());
            
            // Set default values if not provided
            if (event.getRegistrationDate() == null) {
                event.setRegistrationDate(LocalDateTime.now());
            }
            
            emailService.sendUserRegistrationEmail(event);
            
            return ResponseEntity.ok("✅ User registration email sent successfully to: " + event.getEmail());
        } catch (Exception e) {
            log.error("Failed to send test user registration email: {}", e.getMessage());
            return ResponseEntity.badRequest().body("❌ Failed to send email: " + e.getMessage());
        }
    }

    @PostMapping("/job-application")
    public ResponseEntity<String> testJobApplicationEmail(@RequestBody JobApplicationEvent event) {
        try {
            log.info("Testing job application email for: {}", event.getUserEmail());
            
            // Set default values if not provided
            if (event.getApplicationDate() == null) {
                event.setApplicationDate(LocalDateTime.now());
            }
            if (event.getApplicationStatus() == null) {
                event.setApplicationStatus("APPLIED");
            }
            
            emailService.sendJobApplicationEmail(event);
            
            return ResponseEntity.ok("✅ Job application email sent successfully to: " + event.getUserEmail());
        } catch (Exception e) {
            log.error("Failed to send test job application email: {}", e.getMessage());
            return ResponseEntity.badRequest().body("❌ Failed to send email: " + e.getMessage());
        }
    }

    @PostMapping("/sample-user-registration")
    public ResponseEntity<String> sendSampleUserRegistrationEmail(@RequestParam String email) {
        try {
            UserRegistrationEvent event = new UserRegistrationEvent();
            event.setUserId(1L);
            event.setFirstName("John");
            event.setLastName("Doe");
            event.setEmail(email);
            event.setPhoneNumber("+1-234-567-8900");
            event.setRegistrationDate(LocalDateTime.now());
            event.setRegistrationSource("web");
            event.setAddress("123 Main Street");
            event.setCity("New York");
            event.setState("NY");
            event.setCountry("USA");
            event.setJobTitle("Senior Software Developer");
            event.setExperience("5 years");
            
            emailService.sendUserRegistrationEmail(event);
            
            return ResponseEntity.ok("✅ Sample user registration email sent to: " + email);
        } catch (Exception e) {
            log.error("Failed to send sample user registration email: {}", e.getMessage());
            return ResponseEntity.badRequest().body("❌ Failed to send email: " + e.getMessage());
        }
    }

    @PostMapping("/sample-job-application")
    public ResponseEntity<String> sendSampleJobApplicationEmail(@RequestParam String email) {
        try {
            JobApplicationEvent event = new JobApplicationEvent();
            event.setApplicationId(12345L);
            event.setUserId(1L);
            event.setJobId(567L);
            event.setUserEmail(email);
            event.setUserName("John Doe");
            event.setJobTitle("Senior Full Stack Developer");
            event.setCompanyName("Tech Innovations Inc.");
            event.setJobLocation("San Francisco, CA");
            event.setJobType("Full-time");
            event.setSalary(120000.0);
            event.setApplicationStatus("APPLIED");
            event.setApplicationDate(LocalDateTime.now());
            event.setCoverLetter("I am excited to apply for this position...");
            event.setJobDescription("We are looking for a skilled Full Stack Developer to join our dynamic team...");
            event.setRequiredSkills("Java, Spring Boot, React, Node.js, MySQL, Docker");
            event.setExperienceRequired("3-5 years of experience in full-stack development");
            
            emailService.sendJobApplicationEmail(event);
            
            return ResponseEntity.ok("✅ Sample job application email sent to: " + email);
        } catch (Exception e) {
            log.error("Failed to send sample job application email: {}", e.getMessage());
            return ResponseEntity.badRequest().body("❌ Failed to send email: " + e.getMessage());
        }
    }
}