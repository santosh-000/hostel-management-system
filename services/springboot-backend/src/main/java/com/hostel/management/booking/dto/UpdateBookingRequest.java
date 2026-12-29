package com.hostel.management.booking.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateBookingRequest(
        @Size(max = 120) String guestName,
        @Size(max = 50) String guestId,
        @Email @Size(max = 254) String email,
        @Size(max = 30) String roomNumber,
        @JsonAlias("checkIn") LocalDate checkInDate,
        @JsonAlias("checkOut") LocalDate checkOutDate,
        @Size(max = 50) String stayType,
        LocalDate dueDate,
        @JsonAlias("bookingStatus") String status,
        @PositiveOrZero BigDecimal totalAmount) {}
