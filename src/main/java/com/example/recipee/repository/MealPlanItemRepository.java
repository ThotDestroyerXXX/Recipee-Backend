package com.example.recipee.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.recipee.entity.MealPlanItem;
import com.example.recipee.entity.MealPlanItem.MealType;

public interface MealPlanItemRepository extends JpaRepository<MealPlanItem, Long> {
    
    // Find all items for a specific meal plan
    List<MealPlanItem> findByMealPlanId(Long mealPlanId);
    
    // Find items by meal plan and date
    List<MealPlanItem> findByMealPlanIdAndDate(Long mealPlanId, LocalDateTime date);
    
    // Find items by meal plan, date, and meal type
    List<MealPlanItem> findByMealPlanIdAndDateAndMealType(Long mealPlanId, LocalDateTime date, MealType mealType);
    
    // Find all items for a user within a date range
    @Query("SELECT mpi FROM MealPlanItem mpi WHERE mpi.mealPlan.user.id = :userId AND mpi.date BETWEEN :startDate AND :endDate ORDER BY mpi.date, mpi.mealType")
    List<MealPlanItem> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
