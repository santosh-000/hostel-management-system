package com.hostel.management.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @Column(name = "notification_id", length = 50)
    private String notificationId;

    @Column(nullable = false, length = 20)
    private String channel;

    @Column(nullable = false, length = 40)
    private String phone;

    @Column(nullable = false, length = 1600)
    private String message;

    @Column(nullable = false, length = 40)
    private String providerMessageId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Notification() {}

    public Notification(String phone, String message, String providerMessageId) {
        this.notificationId = "NTF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.channel = "SMS";
        this.phone = phone;
        this.message = message;
        this.providerMessageId = providerMessageId;
        this.status = "SENT";
        this.createdAt = Instant.now();
    }

    public String getNotificationId() { return notificationId; }
    public String getChannel() { return channel; }
    public String getPhone() { return phone; }
    public String getMessage() { return message; }
    public String getProviderMessageId() { return providerMessageId; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
