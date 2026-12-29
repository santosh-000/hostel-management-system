package com.hostel.management.complaint.dto;

import jakarta.validation.constraints.Size;

public record UpdateComplaintRequest(
        @Size(max = 120) String guestName,
        @Size(max = 80) String category,
        @Size(max = 20) String priority,
        @Size(max = 2000) String description,
        @Size(max = 30) String roomNumber,
        @Size(max = 30) String status) {}
