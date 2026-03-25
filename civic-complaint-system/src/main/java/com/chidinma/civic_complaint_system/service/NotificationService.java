package com.chidinma.civic_complaint_system.service;

import com.chidinma.civic_complaint_system.entity.Notification;
import org.springframework.messaging.simp.SimpMessagingTemplate;

public class NotificationService {
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendNotification(Long userId, Notification notification) {
        messagingTemplate.convertAndSend("/topic/notifications/" + userId, notification);
    }
}
