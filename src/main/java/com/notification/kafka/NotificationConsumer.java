package com.notification.kafka;

import com.notification.dto.NotificationRequest;
import com.notification.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true")
public class NotificationConsumer {

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(topics = "notification-topic", groupId = "notification-group")
    public void consumeNotification(NotificationRequest request) {
        try {
            log.info("📨 Received notification from Kafka: {}", request.getSubject());
            notificationService.processNotification(request);
            log.info("✅ Kafka notification processed successfully");
        } catch (Exception e) {
            log.error("❌ Error processing Kafka notification: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "alert-topic", groupId = "alert-group")
    public void consumeAlert(NotificationRequest request) {
        try {
            log.info("🚨 Received alert from Kafka: {}", request.getSubject());
            notificationService.processNotification(request);
            log.info("✅ Kafka alert processed successfully");
        } catch (Exception e) {
            log.error("❌ Error processing Kafka alert: {}", e.getMessage());
        }
    }
}

