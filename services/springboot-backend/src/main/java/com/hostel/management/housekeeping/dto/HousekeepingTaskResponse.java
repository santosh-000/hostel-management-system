package com.hostel.management.housekeeping.dto;

import com.hostel.management.housekeeping.HousekeepingTask;
import java.time.Instant;

public record HousekeepingTaskResponse(
        String taskId,
        String roomNumber,
        String taskType,
        String description,
        String priority,
        String status,
        String assignedTo,
        Instant createdAt) {
    public static HousekeepingTaskResponse from(HousekeepingTask task) {
        return new HousekeepingTaskResponse(
                task.getTaskId(),
                task.getRoomNumber(),
                task.getTaskType(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getAssignedTo(),
                task.getCreatedAt());
    }
}
