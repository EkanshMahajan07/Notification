package com.notification.service;

import com.notification.dto.JobApplicationEvent;
import com.notification.dto.UserRegistrationEvent;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@ConditionalOnProperty(name = "spring.mail.host")
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${app.email.from:noreply@jobportal.com}")
    private String fromEmail;

    @Value("${app.email.support:support@jobportal.com}")
    private String supportEmail;

    @Value("${app.email.test-mode:false}")
    private boolean testMode;

    @Value("${app.admin.email:}")
    private String adminEmail;

    public void sendUserRegistrationEmail(UserRegistrationEvent event) {
        try {
            log.info("Sending registration email to: {}", event.getEmail());
            
            // Use the testMode from application.properties
            boolean isTestMode = testMode;
            
            if (isTestMode) {
                // Test mode - simulate email sending
                log.info("🧪 TEST MODE - Simulating user registration email");
                log.info("📧 To: {}", event.getEmail());
                log.info("📧 Subject: Welcome to Job Portal - Registration Successful!");
                log.info("📧 User: {} {}", event.getFirstName(), event.getLastName());
                log.info("📧 Registration Date: {}", event.getRegistrationDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
                log.info("✅ Registration email simulated successfully for: {}", event.getEmail());
                
                // Also simulate admin notification
                String currentAdminEmail = System.getProperty("app.admin.email", adminEmail);
                if (currentAdminEmail != null && !currentAdminEmail.isEmpty()) {
                    log.info("📧 ADMIN NOTIFICATION - New user registration: {} {} ({})", 
                        event.getFirstName(), event.getLastName(), event.getEmail());
                }
                return;
            }
            
            Context context = new Context();
            context.setVariable("firstName", event.getFirstName());
            context.setVariable("lastName", event.getLastName());
            context.setVariable("email", event.getEmail());
            context.setVariable("registrationDate", event.getRegistrationDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
            context.setVariable("profilePicture", event.getProfilePicture());
            context.setVariable("phoneNumber", event.getPhoneNumber());
            context.setVariable("address", event.getAddress());
            context.setVariable("city", event.getCity());
            context.setVariable("state", event.getState());
            context.setVariable("country", event.getCountry());
            context.setVariable("jobTitle", event.getJobTitle());
            context.setVariable("experience", event.getExperience());
            context.setVariable("supportEmail", supportEmail);

            String htmlContent = templateEngine.process("user-registration", context);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(event.getEmail());
            helper.setSubject("Welcome to Job Portal - Registration Successful!");
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);
            log.info("✅ Registration email sent successfully to: {}", event.getEmail());
            
            // Send admin notification about new registration
            sendAdminNotification("New User Registration", 
                String.format("New user registered: %s %s (%s)", 
                    event.getFirstName(), event.getLastName(), event.getEmail()));
            
        } catch (Exception e) {
            log.error("❌ Failed to send registration email to {}: {}", event.getEmail(), e.getMessage());
            throw new RuntimeException("Failed to send registration email", e);
        }
    }

    public void sendJobApplicationEmail(JobApplicationEvent event) {
        try {
            log.info("Sending job application confirmation email to: {}", event.getUserEmail());
            
            // Use the testMode from application.properties
            boolean isTestMode = testMode;
            
            if (isTestMode) {
                // Test mode - simulate email sending
                log.info("🧪 TEST MODE - Simulating job application email");
                log.info("📧 To: {}", event.getUserEmail());
                log.info("📧 Subject: Job Application Confirmation - {} at {}", event.getJobTitle(), event.getCompanyName());
                log.info("📧 User: {}", event.getUserName());
                log.info("📧 Job: {} at {}", event.getJobTitle(), event.getCompanyName());
                log.info("📧 Application Date: {}", event.getApplicationDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
                log.info("📧 Status: {}", event.getApplicationStatus());
                log.info("✅ Job application email simulated successfully for: {}", event.getUserEmail());
                
                // Also simulate admin notification
                String currentAdminEmail = System.getProperty("app.admin.email", adminEmail);
                if (currentAdminEmail != null && !currentAdminEmail.isEmpty()) {
                    log.info("📧 ADMIN NOTIFICATION - New job application: {} applied for {} at {}", 
                        event.getUserName(), event.getJobTitle(), event.getCompanyName());
                }
                return;
            }
            
            Context context = new Context();
            context.setVariable("userName", event.getUserName());
            context.setVariable("jobTitle", event.getJobTitle());
            context.setVariable("companyName", event.getCompanyName());
            context.setVariable("jobLocation", event.getJobLocation());
            context.setVariable("jobType", event.getJobType());
            context.setVariable("salary", event.getSalary() != null ? String.format("$%.2f", event.getSalary()) : "Not specified");
            context.setVariable("applicationDate", event.getApplicationDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
            context.setVariable("applicationStatus", event.getApplicationStatus());
            context.setVariable("jobDescription", event.getJobDescription());
            context.setVariable("requiredSkills", event.getRequiredSkills());
            context.setVariable("experienceRequired", event.getExperienceRequired());
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("applicationId", event.getApplicationId());

            String htmlContent = templateEngine.process("job-application", context);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(event.getUserEmail());
            helper.setSubject("Job Application Confirmation - " + event.getJobTitle() + " at " + event.getCompanyName());
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);
            log.info("✅ Job application email sent successfully to: {}", event.getUserEmail());
            
            // Send admin notification about new job application
            sendAdminNotification("New Job Application", 
                String.format("New application: %s applied for %s at %s", 
                    event.getUserName(), event.getJobTitle(), event.getCompanyName()));
            
        } catch (Exception e) {
            log.error("❌ Failed to send job application email to {}: {}", event.getUserEmail(), e.getMessage());
            throw new RuntimeException("Failed to send job application email", e);
        }
    }
    
    /**
     * Send notification to admin about new registrations or job applications
     */
    private void sendAdminNotification(String subject, String message) {
        try {
            String currentAdminEmail = System.getProperty("app.admin.email", adminEmail);
            
            if (currentAdminEmail == null || currentAdminEmail.isEmpty()) {
                log.warn("⚠️ Admin email not configured - notification not sent: {}", message);
                return;
            }
            
            // Use the testMode from application.properties
            boolean isTestMode = testMode;
            
            if (isTestMode) {
                log.info("📧 ADMIN NOTIFICATION (Test Mode): {} - {}", subject, message);
                return;
            }
            
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(currentAdminEmail);
            helper.setSubject("Job Portal - " + subject);
            helper.setText(message, false); // Plain text for admin notifications

            mailSender.send(mimeMessage);
            log.info("✅ Admin notification sent to: {}", currentAdminEmail);
            
        } catch (Exception e) {
            log.error("❌ Failed to send admin notification: {}", e.getMessage());
            // Don't throw exception - admin notification failure shouldn't break user emails
        }
    }
}