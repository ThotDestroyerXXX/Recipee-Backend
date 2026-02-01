package com.example.recipee.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.example.recipee.dto.response.RecipeDTO;
import com.example.recipee.dto.response.RecipeDetailDTO;
import com.example.recipee.dto.response.RecipeIngredientDTO;
import com.example.recipee.entity.Recipe;
import com.example.recipee.entity.RecipeIngredient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Mapper(componentModel = "spring")
public interface RecipeMapper {

    ObjectMapper objectMapper = new ObjectMapper();

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "instructions", target = "instructions", qualifiedByName = "jsonToList")
    RecipeDTO toDTO(Recipe recipe);

    List<RecipeDTO> toDTOList(List<Recipe> recipes);

    // Map Recipe to RecipeDetailDTO with ingredients
    default RecipeDetailDTO toDetailDTO(Recipe recipe) {
        if (recipe == null) {
            return null;
        }

        return RecipeDetailDTO.builder()
            .id(recipe.getId())
            .name(recipe.getName())
            .description(recipe.getDescription())
            .prepTime(recipe.getPrepTime())
            .cookTime(recipe.getCookTime())
            .servings(recipe.getServings())
            .imageFileName(recipe.getImageFileName())
            .instructions(jsonToList(recipe.getInstructions()))
            .createdAt(recipe.getCreatedAt())
            .updatedAt(recipe.getUpdatedAt())
            .userId(recipe.getUser().getId())
            .ingredients(mapRecipeIngredients(recipe.getRecipeIngredients()))
            .build();
    }

    // Map RecipeIngredient entities to RecipeIngredientDTOs
    default List<RecipeIngredientDTO> mapRecipeIngredients(List<RecipeIngredient> recipeIngredients) {
        if (recipeIngredients == null || recipeIngredients.isEmpty()) {
            return List.of();
        }

        return recipeIngredients.stream()
            .map(ri -> RecipeIngredientDTO.builder()
                .id(ri.getId())
                .ingredientId(ri.getIngredient().getId())
                .ingredientName(ri.getIngredient().getName())
                .quantity(ri.getQuantity())
                .unit(ri.getUnit())
                .build())
            .collect(Collectors.toList());
    }

    @Named("jsonToList")
    default List<String> jsonToList(String json) {
        if (json == null || json.isEmpty()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            // Fallback: treat as single line if not valid JSON
            return List.of(json);
        }
    }

    @Named("listToJson")
    default String listToJson(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
