package com.hostel.management.meals;

import com.hostel.management.meals.dto.DailyMealMenuRequest;
import com.hostel.management.meals.dto.DailyMealMenuResponse;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DailyMealMenuService {
    private final DailyMealMenuRepository menus;

    public DailyMealMenuService(DailyMealMenuRepository menus) {
        this.menus = menus;
    }

    @Transactional(readOnly = true)
    public DailyMealMenuResponse getMenu(LocalDate date) {
        return menus.findById(date)
                .map(DailyMealMenuResponse::from)
                .orElseGet(() -> DailyMealMenuResponse.empty(date));
    }

    @Transactional
    public DailyMealMenuResponse saveMenu(LocalDate date, DailyMealMenuRequest request) {
        String breakfast = request.breakfast().trim();
        String lunch = request.lunch().trim();
        String dinner = request.dinner().trim();
        DailyMealMenu menu = menus.findById(date)
                .map(existing -> {
                    existing.update(breakfast, lunch, dinner);
                    return existing;
                })
                .orElseGet(() -> new DailyMealMenu(date, breakfast, lunch, dinner));
        return DailyMealMenuResponse.from(menus.save(menu));
    }
}
