package com.notification.service;

import com.notification.dto.NotificationRequest;
import com.notification.dto.NotificationResponse;
import com.notification.entity.Notification;
import com.notification.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public void processNotification(NotificationRequest request) {
        try {
            log.info("Processing notification: {}", request);
            
            Notification notification = new Notification();
            notification.setRecipientId(request.getRecipientId());
            notification.setRecipientEmail(request.getRecipientEmail());
            notification.setNotificationType(request.getNotificationType());
            notification.setMessage(request.getMessage());
            notification.setSubject(request.getSubject());
            notification.setSentAt(LocalDateTime.now());
            notification.setIsSent(true);
            notification.setIsRead(false);
            
            notificationRepository.save(notification);
            log.info("Notification saved to database: {}", notification);
            
        } catch (Exception e) {
            log.error("Error processing notification: {}", e.getMessage());
            throw new RuntimeException("Failed to process notification", e);
        }
    }

    public NotificationResponse getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .map(this::convertToResponse)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
    }

    public List<NotificationResponse> getNotificationsByRecipientId(Long recipientId) {
        List<Notification> notifications = notificationRepository.findByRecipientId(recipientId);
        return notifications.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private NotificationResponse convertToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setRecipientId(notification.getRecipientId());
        response.setRecipientEmail(notification.getRecipientEmail());
        response.setMessage(notification.getMessage());
        response.setSubject(notification.getSubject());
        response.setNotificationType(notification.getNotificationType());
        response.setSentAt(notification.getSentAt());
        response.setIsSent(notification.getIsSent());
        response.setIsRead(notification.getIsRead());
        response.setCreatedAt(notification.getCreatedAt());
        response.setUpdatedAt(notification.getUpdatedAt());
        return response;
    }
}

