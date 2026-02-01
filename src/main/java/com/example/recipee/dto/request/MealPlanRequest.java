package com.example.recipee.dto.request;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MealPlanRequest {
    
    @NotNull(message = "Week start date is required")
    private LocalDateTime weekStartDate;

    @Valid
    private List<MealPlanItemRequest> mealPlanItems;
}
