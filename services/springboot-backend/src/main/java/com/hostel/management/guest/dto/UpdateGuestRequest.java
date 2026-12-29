package com.hostel.management.guest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateGuestRequest(
        @Size(max = 120) String guestName,
        @Email @Size(max = 254) String email,
        @Size(max = 40) String phone,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        @Size(max = 24) String aadhaarNumber,
        @Size(max = 120) String organization,
        @Size(max = 120) String emergencyContactName,
        @Size(max = 40) String emergencyContactPhone,
        @Size(max = 500) String address,
        @Size(max = 50) String stayType,
        @Size(max = 30) String status) {}
