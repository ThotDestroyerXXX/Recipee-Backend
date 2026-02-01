package com.example.recipee.dto.request;

import java.time.LocalDateTime;

import com.example.recipee.entity.MealPlanItem.MealType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MealPlanItemRequest {
    
    @NotNull(message = "Recipe ID is required")
    private Long recipeId;
    
    @NotNull(message = "Date is required")
    private LocalDateTime date;
    
    @NotNull(message = "Meal type is required")
    private MealType mealType;
    
    @Positive(message = "Servings must be positive")
    private Integer servings;

    private Long mealPlanId;
}
