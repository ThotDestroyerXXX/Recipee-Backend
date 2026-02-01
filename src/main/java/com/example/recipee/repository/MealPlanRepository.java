package com.example.recipee.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.recipee.entity.MealPlan;

public interface MealPlanRepository extends JpaRepository<MealPlan, Long> {
    
    // Find all meal plans for a specific user
    List<MealPlan> findByUserId(Long userId);
    
    // Find meal plan by user and week start date
    Optional<MealPlan> findByUserIdAndWeekStartDate(Long userId, LocalDateTime weekStartDate);
    
    // Check if a meal plan exists for a user and week
    boolean existsByUserIdAndWeekStartDate(Long userId, LocalDateTime weekStartDate);
    
    // Find meal plans within a date range for a user
    @Query("SELECT m FROM MealPlan m WHERE m.user.id = :userId AND m.weekStartDate BETWEEN :startDate AND :endDate ORDER BY m.weekStartDate")
    List<MealPlan> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Step 1: Fetch meal plan with meal plan items and recipes
    @Query("SELECT DISTINCT m FROM MealPlan m " +
           "LEFT JOIN FETCH m.mealPlanItems mpi " +
           "LEFT JOIN FETCH mpi.recipe " +
           "WHERE m.id = :mealPlanId")
    Optional<MealPlan> findByIdWithMealPlanItems(@Param("mealPlanId") Long mealPlanId);
}
