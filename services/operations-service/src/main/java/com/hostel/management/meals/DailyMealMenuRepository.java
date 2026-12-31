package com.hostel.management.meals;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyMealMenuRepository extends JpaRepository<DailyMealMenu, LocalDate> {}
