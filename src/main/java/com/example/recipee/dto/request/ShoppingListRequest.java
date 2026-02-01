package com.example.recipee.dto.request;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShoppingListRequest {
    
    @NotBlank(message = "Shopping list name is required")
    @Size(max = 100, message = "Shopping list name must not exceed 100 characters")
    private String name;

    // Optional: for shopping lists generated from meal plans
    private Long mealPlanId;

    // Optional: for shopping lists generated from meal plans
    private LocalDateTime weekStartDate;

    private List<ShoppingListItemRequest> items;
}
