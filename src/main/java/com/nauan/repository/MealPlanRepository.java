package com.nauan.repository;

import com.nauan.model.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.sql.Date;
import java.util.List;

public interface MealPlanRepository extends JpaRepository<MealPlan, Integer> {
    List<MealPlan> findByUserIdAndPlanDateBetweenOrderByPlanDateAscMealTypeAsc(int userId, Date startDate, Date endDate);
    List<MealPlan> findByUserIdOrderByPlanDateDesc(int userId);
    void deleteByIdAndUserId(int id, int userId);
}
