package com.example.recipee.dto.request;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecipeRequest {
    
    @NotBlank(message = "Recipe name is required")
    @Size(min = 3, max = 100, message = "Recipe name must be between 3 and 100 characters")
    private String name;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    @Min(value = 0, message = "Prep time must be positive")
    private Integer prepTime;
    
    @Min(value = 0, message = "Cook time must be positive")
    private Integer cookTime;
    
    @Min(value = 1, message = "Servings must be at least 1")
    private Integer servings;
    
    private String imageFileName;
    
    @NotNull(message = "Instructions are required")
    @Size(min = 1, message = "At least one instruction step is required")
    private List<String> instructions;
}
