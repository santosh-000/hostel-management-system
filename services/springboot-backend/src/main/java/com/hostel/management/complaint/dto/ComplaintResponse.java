package com.hostel.management.complaint.dto;

import com.hostel.management.complaint.Complaint;
import java.time.Instant;

public record ComplaintResponse(
        String complaintId,
        String userEmail,
        String guestName,
        String category,
        String priority,
        String description,
        String roomNumber,
        String status,
        Instant createdAt,
        String assignedTo) {
    public static ComplaintResponse from(Complaint complaint) {
        return new ComplaintResponse(
                complaint.getComplaintId(),
                complaint.getUserEmail(),
                complaint.getGuestName(),
                complaint.getCategory(),
                complaint.getPriority(),
                complaint.getDescription(),
                complaint.getRoomNumber(),
                complaint.getStatus(),
                complaint.getCreatedAt(),
                complaint.getAssignedTo());
    }
}
