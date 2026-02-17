package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long recipientId;
    private String recipientEmail;
    private String notificationType;
    private String subject;
    private String message;
}

