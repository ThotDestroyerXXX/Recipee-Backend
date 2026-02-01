package com.example.recipee.dto.response;

import java.time.LocalDateTime;

import com.example.recipee.entity.MealPlanItem.MealType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MealPlanItemDTO {
    private Long id;
    private Long recipeId;
    private String recipeName;
    private LocalDateTime date;
    private MealType mealType;
    private Integer servings;
}
