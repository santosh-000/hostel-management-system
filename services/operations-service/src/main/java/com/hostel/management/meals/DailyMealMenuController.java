package com.hostel.management.meals;

import com.hostel.management.meals.dto.DailyMealMenuRequest;
import com.hostel.management.meals.dto.DailyMealMenuResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meal-menus")
public class DailyMealMenuController {
    private final DailyMealMenuService mealMenuService;

    public DailyMealMenuController(DailyMealMenuService mealMenuService) {
        this.mealMenuService = mealMenuService;
    }

    @GetMapping
    public DailyMealMenuResponse getMenu(@RequestParam LocalDate date) {
        return mealMenuService.getMenu(date);
    }

    @PutMapping("/{date}")
    @PreAuthorize("hasRole('ADMIN')")
    public DailyMealMenuResponse saveMenu(
            @PathVariable LocalDate date,
            @Valid @RequestBody DailyMealMenuRequest request) {
        return mealMenuService.saveMenu(date, request);
    }
}
