package com.notification.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@RestController
@RequestMapping("/api/admin/email")
@Slf4j
public class EmailConfigController {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.email.test-mode:false}")
    private boolean testMode;

    /**
     * Simple Gmail configuration - Just provide your email and app password
     */
    @PostMapping("/setup")
    public ResponseEntity<String> setupSimpleEmail(@RequestParam String yourEmail, 
                                                  @RequestParam String yourAppPassword) {
        try {
            if (mailSender instanceof JavaMailSenderImpl) {
                JavaMailSenderImpl mailSenderImpl = (JavaMailSenderImpl) mailSender;
                
                // Configure Gmail SMTP
                mailSenderImpl.setHost("smtp.gmail.com");
                mailSenderImpl.setPort(587);
                mailSenderImpl.setUsername(yourEmail);
                mailSenderImpl.setPassword(yourAppPassword);
                
                Properties props = mailSenderImpl.getJavaMailProperties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.starttls.required", "true");
                
                // Set admin email for notifications
                System.setProperty("app.admin.email", yourEmail);
                System.setProperty("app.email.test-mode", "false");
                
                log.info("✅ Email configured successfully for: {}", yourEmail);
                return ResponseEntity.ok("✅ Email configured! You will now receive notifications at: " + yourEmail);
            }
            
            return ResponseEntity.badRequest().body("❌ Unable to configure email");
            
        } catch (Exception e) {
            log.error("❌ Failed to configure email: {}", e.getMessage());
            return ResponseEntity.badRequest().body("❌ Failed to configure email: " + e.getMessage());
        }
    }

    /**
     * Enable/disable test mode
     */
    @PostMapping("/test-mode/{enabled}")
    public ResponseEntity<String> setTestMode(@PathVariable boolean enabled) {
        try {
            System.setProperty("app.email.test-mode", String.valueOf(enabled));
            log.info("🧪 Test mode {} ", enabled ? "ENABLED" : "DISABLED");
            
            return ResponseEntity.ok(enabled ? 
                "🧪 Test mode ENABLED - Emails will be simulated only" : 
                "📧 Test mode DISABLED - Real emails will be sent");
                
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Failed to set test mode: " + e.getMessage());
        }
    }

    /**
     * Check email configuration status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        
        if (mailSender instanceof JavaMailSenderImpl) {
            JavaMailSenderImpl mailSenderImpl = (JavaMailSenderImpl) mailSender;
            
            status.put("configured", mailSenderImpl.getUsername() != null && !mailSenderImpl.getUsername().isEmpty());
            status.put("emailAddress", mailSenderImpl.getUsername());
            status.put("adminEmail", System.getProperty("app.admin.email", adminEmail));
            status.put("testMode", testMode);
        }
        
        return ResponseEntity.ok(status);
    }
}