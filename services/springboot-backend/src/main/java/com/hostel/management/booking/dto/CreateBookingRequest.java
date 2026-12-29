package com.hostel.management.booking.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateBookingRequest(
        @Size(max = 50) String bookingId,
        @NotBlank @Size(max = 120) String guestName,
        @Size(max = 50) String guestId,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 30) String roomNumber,
        @NotNull @JsonAlias("checkIn") LocalDate checkInDate,
        @JsonAlias("checkOut") LocalDate checkOutDate,
        @Size(max = 50) String stayType,
        LocalDate dueDate,
        @JsonAlias("dueAmount") @PositiveOrZero BigDecimal totalAmount) {}
