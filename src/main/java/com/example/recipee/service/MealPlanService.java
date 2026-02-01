package com.example.recipee.service;


import java.time.LocalDateTime;
import java.util.Optional;

import com.example.recipee.dto.request.MealPlanItemRequest;
import com.example.recipee.dto.request.MealPlanRequest;
import com.example.recipee.dto.request.MoveMealPlanItemRequest;
import com.example.recipee.dto.response.MealPlanDTO;
import com.example.recipee.dto.response.MealPlanItemDTO;

public interface MealPlanService {
    MealPlanDTO createMealPlan(MealPlanRequest request);
    Optional<MealPlanDTO> getMealPlanForWeek(LocalDateTime weekStartDate);
    void deleteMealPlan(Long mealPlanId);
    MealPlanItemDTO addMealItem(MealPlanItemRequest request);
    MealPlanItemDTO updateMealItem(Long mealPlanItemId, MealPlanItemRequest request);
    void deleteMealPlanItem(Long mealPlanItemId);
    MealPlanItemDTO moveMealItem(Long mealPlanItemId, MoveMealPlanItemRequest request);
}
