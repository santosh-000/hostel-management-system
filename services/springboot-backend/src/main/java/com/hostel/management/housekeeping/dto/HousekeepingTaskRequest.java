package com.hostel.management.housekeeping.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HousekeepingTaskRequest(
        @NotBlank @Size(max = 30) String roomNumber,
        @NotBlank @Size(max = 80) String taskType,
        @NotBlank @Size(max = 1000) String description,
        @NotBlank @Size(max = 20) String priority,
        @Size(max = 30) String status) {}
