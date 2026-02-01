package com.example.recipee.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.recipee.dto.request.RecipeRequest;
import com.example.recipee.dto.response.RecipeDTO;
import com.example.recipee.dto.response.RecipeDetailDTO;
import com.example.recipee.entity.Recipe;
import com.example.recipee.mapper.RecipeMapper;
import com.example.recipee.repository.RecipeRepository;
import com.example.recipee.security.CustomUserDetails;
import com.example.recipee.service.RecipeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;

    @Override
    public Optional<List<RecipeDTO>> findAll() {
        // Get the authenticated user from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            Long userId = userDetails.getId();
            
            // Find all recipes for the authenticated user
            List<Recipe> recipes = recipeRepository.findByUserId(userId);
            List<RecipeDTO> recipeDTOs = recipeMapper.toDTOList(recipes);
            return Optional.of(recipeDTOs);
        }
        
        return Optional.empty();
    }

    @Override
    public Optional<RecipeDetailDTO> findById(Long id) {
        // Get the authenticated user from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            Long userId = userDetails.getId();
            
            // Find recipe by id with ingredients eagerly loaded
            Recipe recipe = recipeRepository.findByIdWithIngredients(id);
            
            // Check if recipe exists and belongs to the authenticated user
            if (recipe != null && recipe.getUser().getId().equals(userId)) {
                return Optional.of(recipeMapper.toDetailDTO(recipe));
            }
        }
        
        return Optional.empty();
    }

    @Override
    public RecipeDTO create(RecipeRequest request) {
        // Get the authenticated user from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            
            // Convert instructions list to JSON string using mapper
            String instructionsJson = recipeMapper.listToJson(request.getInstructions());
            
            // Build recipe entity with all fields from request
            Recipe recipe = Recipe.builder()
                .name(request.getName())
                .description(request.getDescription())
                .prepTime(request.getPrepTime())
                .cookTime(request.getCookTime())
                .servings(request.getServings())
                .imageFileName(request.getImageFileName())
                .instructions(instructionsJson)
                .user(userDetails.getUser())
                .build();
            
            // Save the recipe
            Recipe savedRecipe = recipeRepository.save(recipe);
            
            // Map entity to response DTO
            return recipeMapper.toDTO(savedRecipe);
        }
        
        throw new IllegalStateException("User not authenticated");
    }

    @Override
    public Optional<RecipeDTO> update(Long id, RecipeRequest request) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            Long userId = userDetails.getId();
            
            return recipeRepository.findById(id)
                .filter(recipe -> recipe.getUser().getId().equals(userId))
                .map(existingRecipe -> {
                    // Update fields
                    existingRecipe.setName(request.getName());
                    existingRecipe.setDescription(request.getDescription());
                    existingRecipe.setPrepTime(request.getPrepTime());
                    existingRecipe.setCookTime(request.getCookTime());
                    existingRecipe.setServings(request.getServings());
                    existingRecipe.setImageFileName(request.getImageFileName());
                    
                    // Convert instructions list to JSON string
                    String instructionsJson = recipeMapper.listToJson(request.getInstructions());
                    existingRecipe.setInstructions(instructionsJson);
                    
                    // Save updated recipe
                    Recipe updatedRecipe = recipeRepository.save(existingRecipe);
                    
                    // Map to DTO and return
                    return recipeMapper.toDTO(updatedRecipe);
                });
                
        }
        
        return Optional.empty();
    }

    @Override
    public boolean delete(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            Long userId = userDetails.getId();
            
            return recipeRepository.findById(id)
                .filter(recipe -> recipe.getUser().getId().equals(userId))
                .map(recipe -> {
                    recipeRepository.delete(recipe);
                    return true;
                })
                .orElse(false);
        }
        
        return false;
    }

    @Override
    public Optional<List<RecipeDTO>> searchRecipes(String query) {
        // Get the authenticated user from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            Long userId = userDetails.getId();
            
            // Search recipes by query for the authenticated user
            List<Recipe> recipes = recipeRepository.searchByUserIdAndQuery(userId, query);
            List<RecipeDTO> recipeDTOs = recipeMapper.toDTOList(recipes);
            return Optional.of(recipeDTOs);
        }
        
        return Optional.empty();
    }
    
}
