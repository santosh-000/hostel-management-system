package com.hostel.management.guest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record GuestRequest(
        @Size(max = 50) String guestId,
        @NotBlank @Size(max = 120) String guestName,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 40) String phone,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        @Size(max = 24) String aadhaarNumber,
        @Size(max = 120) String organization,
        @Size(max = 120) String emergencyContactName,
        @Size(max = 40) String emergencyContactPhone,
        @Size(max = 500) String address,
        @Size(max = 50) String stayType) {}
