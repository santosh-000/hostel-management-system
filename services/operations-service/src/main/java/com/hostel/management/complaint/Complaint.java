package com.hostel.management.complaint;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "complaints")
public class Complaint {
    @Id
    @Column(name = "complaint_id", length = 50)
    private String complaintId;

    @Column(name = "user_email", nullable = false, length = 254)
    private String userEmail;

    @Column(name = "guest_name", nullable = false, length = 120)
    private String guestName;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "room_number", length = 30)
    private String roomNumber;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "assigned_to", length = 120)
    private String assignedTo;

    @Version
    private long version;

    protected Complaint() {}

    public Complaint(
            String userEmail,
            String guestName,
            String category,
            String priority,
            String description,
            String roomNumber) {
        this.complaintId = "CMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.userEmail = userEmail.trim().toLowerCase();
        this.guestName = guestName;
        this.category = category;
        this.priority = priority;
        this.description = description;
        this.roomNumber = roomNumber;
        this.status = "OPEN";
        this.createdAt = Instant.now();
    }

    public String getComplaintId() { return complaintId; }
    public String getUserEmail() { return userEmail; }
    public String getGuestName() { return guestName; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public String getDescription() { return description; }
    public String getRoomNumber() { return roomNumber; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public String getAssignedTo() { return assignedTo; }

    public void update(
            String guestName, String category, String priority, String description, String roomNumber, String status) {
        if (guestName != null) this.guestName = guestName;
        if (category != null) this.category = category;
        if (priority != null) this.priority = priority;
        if (description != null) this.description = description;
        if (roomNumber != null) this.roomNumber = roomNumber;
        if (status != null) this.status = status;
    }

    public void assign(String assignedTo) {
        this.assignedTo = assignedTo;
        this.status = "IN_PROGRESS";
    }

    public void resolve() {
        this.status = "RESOLVED";
    }
}
