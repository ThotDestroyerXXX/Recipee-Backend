package com.example.recipee.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.recipee.dto.request.RecipeRequest;
import com.example.recipee.dto.response.RecipeDTO;
import com.example.recipee.dto.response.RecipeDetailDTO;
import com.example.recipee.service.RecipeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;
    
    @GetMapping
    public ResponseEntity<List<RecipeDTO>> getAllRecipes() {
        return recipeService.findAll()
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(List.of())); // Return empty list if no recipes
    }

    // Search recipes by name or description (must be before /{id} to avoid path conflict)
    @GetMapping("/search")
    public ResponseEntity<List<RecipeDTO>> searchRecipes(
            @RequestParam(value = "q", required = false, defaultValue = "") String query) {
        
        // Return empty list if query is blank
        if (query.isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        
        return recipeService.searchRecipes(query)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(List.of()));
    }

    @PostMapping
    public ResponseEntity<RecipeDTO> createRecipe(@Valid @RequestBody RecipeRequest request) {
        RecipeDTO createdRecipe = recipeService.create(request);
        return ResponseEntity.status(201).body(createdRecipe);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeDetailDTO> getRecipeById(@PathVariable Long id) {
        return recipeService.findById(id)
            .map(ResponseEntity::ok)                    // 200 OK if found
            .orElse(ResponseEntity.notFound().build()); // 404 if not found
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecipeDTO> updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody RecipeRequest request) {
        return recipeService.update(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        boolean deleted = recipeService.delete(id);
        return deleted 
            ? ResponseEntity.noContent().build()  // 204 No Content
            : ResponseEntity.notFound().build();   // 404 Not Found
    }
}
