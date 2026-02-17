package com.notification.kafka;

import com.notification.dto.JobApplicationEvent;
import com.notification.dto.UserRegistrationEvent;
import com.notification.service.EmailService;
import com.notification.service.NotificationService;
import com.notification.dto.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true")
public class EventConsumer {

    @Autowired
    private EmailService emailService;

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(topics = "user-registration", groupId = "notification-group")
    public void handleUserRegistration(UserRegistrationEvent event) {
        try {
            log.info("🆕 Received user registration event for user: {} ({})", 
                    event.getFirstName() + " " + event.getLastName(), event.getEmail());
            
            // Send welcome email
            emailService.sendUserRegistrationEmail(event);
            
            // Save notification to database
            NotificationRequest notification = new NotificationRequest();
            notification.setRecipientId(event.getUserId());
            notification.setRecipientEmail(event.getEmail());
            notification.setNotificationType("USER_REGISTRATION");
            notification.setSubject("Welcome to Job Portal - Registration Successful!");
            notification.setMessage(String.format("Welcome %s %s! Your account has been successfully created on %s", 
                    event.getFirstName(), event.getLastName(), event.getRegistrationDate()));
            
            notificationService.processNotification(notification);
            
            log.info("✅ User registration notification processed successfully for: {}", event.getEmail());
            
        } catch (Exception e) {
            log.error("❌ Error processing user registration event for {}: {}", event.getEmail(), e.getMessage());
        }
    }

    @KafkaListener(topics = "job-application", groupId = "notification-group")
    public void handleJobApplication(JobApplicationEvent event) {
        try {
            log.info("💼 Received job application event for user: {} applying to: {} at {}", 
                    event.getUserName(), event.getJobTitle(), event.getCompanyName());
            
            // Send job application confirmation email
            emailService.sendJobApplicationEmail(event);
            
            // Save notification to database
            NotificationRequest notification = new NotificationRequest();
            notification.setRecipientId(event.getUserId());
            notification.setRecipientEmail(event.getUserEmail());
            notification.setNotificationType("JOB_APPLICATION");
            notification.setSubject("Job Application Confirmation - " + event.getJobTitle());
            notification.setMessage(String.format("Your application for %s at %s has been submitted successfully. Application ID: #%d", 
                    event.getJobTitle(), event.getCompanyName(), event.getApplicationId()));
            
            notificationService.processNotification(notification);
            
            log.info("✅ Job application notification processed successfully for: {}", event.getUserEmail());
            
        } catch (Exception e) {
            log.error("❌ Error processing job application event for {}: {}", event.getUserEmail(), e.getMessage());
        }
    }

    @KafkaListener(topics = "job-application-status", groupId = "notification-group")
    public void handleJobApplicationStatusUpdate(JobApplicationEvent event) {
        try {
            log.info("📋 Received job application status update for user: {} - Status: {}", 
                    event.getUserName(), event.getApplicationStatus());
            
            // Send status update email (reuse the same template with different content)
            emailService.sendJobApplicationEmail(event);
            
            // Save notification to database
            NotificationRequest notification = new NotificationRequest();
            notification.setRecipientId(event.getUserId());
            notification.setRecipientEmail(event.getUserEmail());
            notification.setNotificationType("JOB_STATUS_UPDATE");
            notification.setSubject("Application Status Update - " + event.getJobTitle());
            notification.setMessage(String.format("Your application for %s at %s has been updated to: %s", 
                    event.getJobTitle(), event.getCompanyName(), event.getApplicationStatus()));
            
            notificationService.processNotification(notification);
            
            log.info("✅ Job application status update processed successfully for: {}", event.getUserEmail());
            
        } catch (Exception e) {
            log.error("❌ Error processing job application status update for {}: {}", event.getUserEmail(), e.getMessage());
        }
    }
}