package com.example.recipee.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.recipee.dto.request.MealPlanItemRequest;
import com.example.recipee.dto.request.MealPlanRequest;
import com.example.recipee.dto.request.MoveMealPlanItemRequest;
import com.example.recipee.dto.response.MealPlanDTO;
import com.example.recipee.dto.response.MealPlanItemDTO;
import com.example.recipee.service.MealPlanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/meal-plans")
@RequiredArgsConstructor
public class MealPlanController {

    private final MealPlanService mealPlanService;

    // ================ Meal Plan Endpoints ===================
    
    /**
     * @param request The meal plan creation request
     * @return ResponseEntity with created meal plan
     */
    @PostMapping
    public ResponseEntity<MealPlanDTO> createMealPlan(@Valid @RequestBody MealPlanRequest request) {
        
        MealPlanDTO createdMealPlan = mealPlanService.createMealPlan(request);
        return ResponseEntity.status(201).body(createdMealPlan);
    }

    /**
     * Alternative: Get current week's meal plan
     * Automatically calculates the current week's Monday
     * 
     * Example: GET /api/meal-plans/current
     */
    @GetMapping("/current")
    public ResponseEntity<MealPlanDTO> getCurrentWeekMealPlan() {
        LocalDateTime currentWeekStart = getCurrentWeekStart();
        return mealPlanService.getMealPlanForWeek(currentWeekStart)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(null)); // or return 404 Not Found as preferred
    }

    @GetMapping
    public ResponseEntity<MealPlanDTO> getMealPlan(
            @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
            LocalDate weekStartDate) {
        
        // Convert LocalDate to LocalDateTime at start of day
        LocalDateTime weekStartDateTime = weekStartDate.atStartOfDay();
        
        return mealPlanService.getMealPlanForWeek(weekStartDateTime)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(null)); // or return 404 Not Found as preferred
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMealPlan(@PathVariable Long id) {
        
        mealPlanService.deleteMealPlan(id);
        return ResponseEntity.noContent().build();
    }

    // ================ Meal Plan Items Endpoints ===================

    @PostMapping("/items")
    public ResponseEntity<MealPlanItemDTO> addMealPlanItems(
            @Valid @RequestBody MealPlanItemRequest request) {
        
        MealPlanItemDTO item = mealPlanService.addMealItem(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<MealPlanItemDTO> updateMealPlanItem(
            @PathVariable Long id,
            @Valid @RequestBody MealPlanItemRequest request) {
        
        MealPlanItemDTO updatedItem = mealPlanService.updateMealItem(id, request);
        
        return ResponseEntity.ok(updatedItem);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteMealPlanItem(@PathVariable Long id) {
        
        mealPlanService.deleteMealPlanItem(id);
        
        return ResponseEntity.noContent().build();
    }

    /**
     * Move/reschedule a meal to a different date/time
     * PATCH /api/meal-plans/items/123/move
     */
    @PatchMapping("/items/{itemId}/move")
    public ResponseEntity<MealPlanItemDTO> moveMealItem(
            @PathVariable Long itemId,
            @Valid @RequestBody MoveMealPlanItemRequest dto) {
        
        MealPlanItemDTO moved = mealPlanService
            .moveMealItem(itemId, dto);
        
        return ResponseEntity.ok(moved);
    }


    // ================ Helper Methods ===================
    
    private LocalDateTime getCurrentWeekStart() {
        LocalDate today = LocalDate.now();
        // Get Monday of current week
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1L);
        return monday.atStartOfDay();
    }
}
