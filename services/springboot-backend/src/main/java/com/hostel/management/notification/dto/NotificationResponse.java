package com.hostel.management.notification.dto;

import com.hostel.management.notification.Notification;
import java.time.Instant;

public record NotificationResponse(
        String notificationId,
        String channel,
        String phone,
        String message,
        String providerMessageId,
        String status,
        Instant createdAt) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getNotificationId(),
                notification.getChannel(),
                notification.getPhone(),
                notification.getMessage(),
                notification.getProviderMessageId(),
                notification.getStatus(),
                notification.getCreatedAt());
    }
}
