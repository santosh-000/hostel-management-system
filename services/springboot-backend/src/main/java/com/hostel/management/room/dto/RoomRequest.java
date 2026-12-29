package com.hostel.management.room.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RoomRequest(
        @NotBlank @Size(max = 30) String roomNumber,
        @NotBlank @Size(max = 80) String roomType,
        @Min(1) int capacity,
        @NotNull @DecimalMin(value = "0.00") BigDecimal price) {}
