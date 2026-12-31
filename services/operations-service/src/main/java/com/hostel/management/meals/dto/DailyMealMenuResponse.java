package com.hostel.management.meals.dto;

import com.hostel.management.meals.DailyMealMenu;
import java.time.LocalDate;

public record DailyMealMenuResponse(
        LocalDate date, String breakfast, String lunch, String dinner) {
    public static DailyMealMenuResponse from(DailyMealMenu menu) {
        return new DailyMealMenuResponse(
                menu.getDate(),
                menu.getBreakfast(),
                menu.getLunch(),
                menu.getDinner());
    }

    public static DailyMealMenuResponse empty(LocalDate date) {
        return new DailyMealMenuResponse(date, null, null, null);
    }
}
