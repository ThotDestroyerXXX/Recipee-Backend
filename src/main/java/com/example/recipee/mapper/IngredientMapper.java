package com.example.recipee.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.example.recipee.dto.response.IngredientDTO;
import com.example.recipee.entity.Ingredient;
import com.fasterxml.jackson.databind.ObjectMapper;

@Mapper(componentModel = "spring")
public interface IngredientMapper {
    ObjectMapper objectMapper = new ObjectMapper();

    // map Ingredient entity to DTO
    IngredientDTO toDTO(Ingredient ingredient);

    // map Ingredient DTO to entity
    Ingredient toEntity(IngredientDTO ingredientDTO);

    // map list of Ingredient entities to DTOs
    default List<IngredientDTO> toDTOList(List<Ingredient> ingredients) {
        if (ingredients == null) {
            return List.of();
        }
        return ingredients.stream()
                .map(this::toDTO)
                .toList();
    }
}
