package com.hostel.management.housekeeping;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "housekeeping_tasks")
public class HousekeepingTask {
    @Id
    @Column(name = "task_id", length = 50)
    private String taskId;

    @Column(name = "room_number", nullable = false, length = 30)
    private String roomNumber;

    @Column(nullable = false, length = 80)
    private String taskType;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "assigned_to", length = 120)
    private String assignedTo;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected HousekeepingTask() {}

    public HousekeepingTask(
            String roomNumber, String taskType, String description, String priority) {
        this.taskId = "HKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.roomNumber = roomNumber;
        this.taskType = taskType;
        this.description = description;
        this.priority = priority;
        this.status = "OPEN";
        this.createdAt = Instant.now();
    }

    public String getTaskId() { return taskId; }
    public String getRoomNumber() { return roomNumber; }
    public String getTaskType() { return taskType; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public String getAssignedTo() { return assignedTo; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(String roomNumber, String taskType, String description, String priority, String status) {
        if (roomNumber != null) this.roomNumber = roomNumber;
        if (taskType != null) this.taskType = taskType;
        if (description != null) this.description = description;
        if (priority != null) this.priority = priority;
        if (status != null) this.status = status;
    }

    public void assign(String assignedTo) {
        this.assignedTo = assignedTo;
        this.status = "IN_PROGRESS";
    }

    public void complete() {
        this.status = "COMPLETED";
    }
}
