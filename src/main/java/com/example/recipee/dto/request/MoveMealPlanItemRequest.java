package com.example.recipee.dto.request;

import java.time.LocalDateTime;

import com.example.recipee.entity.MealPlanItem.MealType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MoveMealPlanItemRequest {
    @NotNull(message = "New date is required")
    private LocalDateTime newDate;

    @NotNull(message = "New meal type is required")
    private MealType newMealType;
}
