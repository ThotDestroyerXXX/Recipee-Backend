package com.example.recipee.service;

import java.util.List;
import java.util.Optional;

import com.example.recipee.dto.request.IngredientRequest;
import com.example.recipee.dto.response.IngredientDTO;

public interface IngredientService {
    Optional<List<IngredientDTO>> getAllIngredients();
    Optional<IngredientDTO> getIngredientById(Long id);
    IngredientDTO createIngredient(IngredientRequest ingredientRequest);
    Optional<IngredientDTO> updateIngredient(Long id, IngredientRequest ingredientRequest);
    boolean deleteIngredient(Long id);
}
