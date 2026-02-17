package com.notification.controller;

import com.notification.dto.NotificationRequest;
import com.notification.dto.NotificationResponse;
import com.notification.kafka.NotificationProducer;
import com.notification.security.JwtProvider;
import com.notification.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Slf4j
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired(required = false)
    private NotificationProducer notificationProducer;

    @Autowired
    private JwtProvider jwtProvider;

    @Value("${kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Value("${jwt.enabled:true}")
    private boolean jwtEnabled;

    // PUBLIC ENDPOINTS - No JWT Required
    @GetMapping("/public/test")
    public ResponseEntity<String> publicTest() {
        return ResponseEntity.ok("🎉 Public notification endpoint working! No authentication needed.");
    }

    @GetMapping("/public/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "Notification Service");
        status.put("status", "✅ Running");
        status.put("jwt_enabled", jwtEnabled);
        status.put("kafka_enabled", kafkaEnabled);
        status.put("port", "8086");
        return ResponseEntity.ok(status);
    }

    @PostMapping("/public/generate-jwt")
    public ResponseEntity<Map<String, String>> generateTestJWT() {
        try {
            // Generate a test JWT token
            String testToken = jwtProvider.generateToken("testuser123", "test@example.com");
            Map<String, String> response = new HashMap<>();
            response.put("token", testToken);
            response.put("type", "Bearer");
            response.put("message", "✅ Test JWT generated successfully! Use this token for protected endpoints.");
            response.put("usage", "Add 'Authorization: Bearer " + testToken + "' to your headers");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate JWT: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // PROTECTED ENDPOINTS - JWT Required (when enabled)
    @GetMapping("/test-jwt")
    public ResponseEntity<Map<String, Object>> testJWT() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🔐 JWT Authentication working!");
        response.put("user", getAuthenticatedUserId());
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendNotification(@RequestBody NotificationRequest request) {
        Map<String, String> response = new HashMap<>();
        
        try {
            if (kafkaEnabled && notificationProducer != null) {
                // Send via Kafka (asynchronous)
                notificationProducer.sendNotification(request);
                response.put("message", "📨 Notification queued via Kafka!");
                response.put("method", "Asynchronous (Kafka)");
            } else {
                // Process directly (synchronous)
                notificationService.processNotification(request);
                response.put("message", "✅ Notification sent directly!");
                response.put("method", "Synchronous (Direct)");
            }
            
            response.put("kafka_enabled", String.valueOf(kafkaEnabled));
            response.put("user", getAuthenticatedUserId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error sending notification: {}", e.getMessage());
            response.put("error", "❌ Failed to send: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/user/{recipientId}")
    public ResponseEntity<List<NotificationResponse>> getUserNotifications(@PathVariable Long recipientId) {
        try {
            List<NotificationResponse> notifications = notificationService.getNotificationsByRecipientId(recipientId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "✅ Notification Service Running");
        health.put("jwt_auth", jwtEnabled ? "🔐 Enabled" : "🔓 Disabled");
        health.put("kafka_messaging", kafkaEnabled ? "📨 Enabled" : "📝 Direct Processing");
        health.put("database", "🗄️ MySQL Connected");
        return ResponseEntity.ok(health);
    }

    private String getAuthenticatedUserId() {
        if (!jwtEnabled) {
            return "no-auth";
        }
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return (String) authentication.getPrincipal();
        }
        return "anonymous";
    }
}

