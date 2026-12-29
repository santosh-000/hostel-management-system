package com.hostel.management.booking.dto;

import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CheckoutRequest(LocalDate checkOut, @PositiveOrZero BigDecimal dueAmount) {}
