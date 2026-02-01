package com.example.recipee.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.recipee.dto.response.MealPlanDTO;
import com.example.recipee.dto.response.MealPlanItemDTO;
import com.example.recipee.entity.MealPlan;
import com.example.recipee.entity.MealPlanItem;
import com.fasterxml.jackson.databind.ObjectMapper;

@Mapper(componentModel = "spring")
public interface MealPlanMapper {

    ObjectMapper objectMapper = new ObjectMapper();

    @Mapping(target = "mealPlanItems", expression = "java(toMealPlanItemDTOList(mealPlan.getMealPlanItems()))")
    MealPlanDTO toDTO(MealPlan mealPlan);

    List<MealPlanDTO> toDTOList(List<MealPlan> mealPlans);
    
    // Map MealPlanItem entity to DTO
    @Mapping(source = "recipe.id", target = "recipeId")
    @Mapping(source = "recipe.name", target = "recipeName")
    MealPlanItemDTO toMealPlanItemDTO(MealPlanItem mealPlanItem);
    
    // Map list of MealPlanItem entities to DTOs
    default List<MealPlanItemDTO> toMealPlanItemDTOList(List<MealPlanItem> items) {
        if (items == null) {
            return List.of();
        }
        return items.stream()
                .map(this::toMealPlanItemDTO)
                .toList();
    }
}
