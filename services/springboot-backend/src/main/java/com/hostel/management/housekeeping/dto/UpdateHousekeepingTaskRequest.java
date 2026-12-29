package com.hostel.management.housekeeping.dto;

import jakarta.validation.constraints.Size;

public record UpdateHousekeepingTaskRequest(
        @Size(max = 30) String roomNumber,
        @Size(max = 80) String taskType,
        @Size(max = 1000) String description,
        @Size(max = 20) String priority,
        @Size(max = 30) String status) {}
