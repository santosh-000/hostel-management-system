package com.hostel.management.meals.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DailyMealMenuRequest(
        @NotBlank @Size(max = 2000) String breakfast,
        @NotBlank @Size(max = 2000) String lunch,
        @NotBlank @Size(max = 2000) String dinner) {}
