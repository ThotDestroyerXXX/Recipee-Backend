package com.example.recipee.service;

import java.util.List;
import java.util.Optional;

import com.example.recipee.dto.request.RecipeRequest;
import com.example.recipee.dto.response.RecipeDTO;
import com.example.recipee.dto.response.RecipeDetailDTO;

public interface RecipeService {
    Optional<List<RecipeDTO>> findAll();
    Optional<RecipeDetailDTO> findById(Long id);
    RecipeDTO create(RecipeRequest request);
    Optional<RecipeDTO> update(Long id, RecipeRequest request);
    boolean delete(Long id);
    Optional<List<RecipeDTO>> searchRecipes(String query);
}
