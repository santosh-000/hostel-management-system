package com.hostel.management.meals;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "daily_meal_menus")
public class DailyMealMenu {
    @Id
    @Column(name = "menu_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 2000)
    private String breakfast;

    @Column(nullable = false, length = 2000)
    private String lunch;

    @Column(nullable = false, length = 2000)
    private String dinner;

    protected DailyMealMenu() {}

    public DailyMealMenu(LocalDate date, String breakfast, String lunch, String dinner) {
        this.date = date;
        this.breakfast = breakfast;
        this.lunch = lunch;
        this.dinner = dinner;
    }

    public LocalDate getDate() { return date; }
    public String getBreakfast() { return breakfast; }
    public String getLunch() { return lunch; }
    public String getDinner() { return dinner; }

    public void update(String breakfast, String lunch, String dinner) {
        this.breakfast = breakfast;
        this.lunch = lunch;
        this.dinner = dinner;
    }
}
