package com.example.recipee.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MealPlanDTO {
    private Long id;
    private LocalDateTime weekStartDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MealPlanItemDTO> mealPlanItems;
    private ShoppingListDTO shoppingList;
}
