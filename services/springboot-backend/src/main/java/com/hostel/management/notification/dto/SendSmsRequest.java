package com.hostel.management.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SendSmsRequest(
        @NotBlank
                @Pattern(
                        regexp = "^(\\+?[1-9][0-9]{7,14}|[0-9]{10})$",
                        message = "Phone must be a valid international number or a 10-digit Indian number")
                String phone,
        @NotBlank @Size(max = 1600) String message) {}
