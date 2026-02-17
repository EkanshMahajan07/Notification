package com.notification.kafka;

import com.notification.dto.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true")
public class NotificationProducer {

    @Autowired
    private KafkaTemplate<String, NotificationRequest> kafkaTemplate;

    public void sendNotification(NotificationRequest notificationRequest) {
        try {
            log.info("Sending notification to Kafka: {}", notificationRequest.getSubject());
            kafkaTemplate.send("notification-topic", notificationRequest);
            log.info("✅ Notification sent to Kafka successfully");
        } catch (Exception e) {
            log.error("❌ Failed to send notification to Kafka: {}", e.getMessage());
            throw new RuntimeException("Kafka send failed", e);
        }
    }

    public void sendAlert(NotificationRequest alertRequest) {
        try {
            log.info("Sending alert to Kafka: {}", alertRequest.getSubject());
            kafkaTemplate.send("alert-topic", alertRequest);
            log.info("✅ Alert sent to Kafka successfully");
        } catch (Exception e) {
            log.error("❌ Failed to send alert to Kafka: {}", e.getMessage());
            throw new RuntimeException("Kafka send failed", e);
        }
    }
}

