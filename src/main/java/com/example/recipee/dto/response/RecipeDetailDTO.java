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
public class RecipeDetailDTO {
    
    private Long id;
    private String name;
    private String description;
    private Integer prepTime;
    private Integer cookTime;
    private Integer servings;
    private String imageFileName;
    private List<String> instructions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long userId;
    
    // Additional field for detailed view
    private List<RecipeIngredientDTO> ingredients;
}
