package com.hostel.management.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateComplaintRequest(
        @NotBlank @Size(max = 120) String guestName,
        @NotBlank @Size(max = 80) String category,
        @NotBlank @Size(max = 20) String priority,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 30) String roomNumber) {}
