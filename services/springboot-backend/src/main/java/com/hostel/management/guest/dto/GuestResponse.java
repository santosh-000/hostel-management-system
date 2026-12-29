package com.hostel.management.guest.dto;

import com.hostel.management.guest.Guest;
import java.time.LocalDate;

public record GuestResponse(
        String guestId,
        String guestName,
        String email,
        String phone,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        String aadhaarNumber,
        String organization,
        String emergencyContactName,
        String emergencyContactPhone,
        String address,
        String stayType,
        String status) {
    public static GuestResponse from(Guest guest) {
        return new GuestResponse(
                guest.getGuestId(),
                guest.getGuestName(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getCheckInDate(),
                guest.getCheckOutDate(),
                guest.getAadhaarNumber(),
                guest.getOrganization(),
                guest.getEmergencyContactName(),
                guest.getEmergencyContactPhone(),
                guest.getAddress(),
                guest.getStayType(),
                guest.getStatus());
    }
}
