package com.example.recipee.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.recipee.dto.request.ShoppingListItemRequest;
import com.example.recipee.dto.request.ShoppingListRequest;
import com.example.recipee.dto.response.ShoppingListDTO;
import com.example.recipee.service.ShoppingListService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/shopping-lists")
@RequiredArgsConstructor
public class ShoppingListController {

    private final ShoppingListService shoppingListService;
    
    /**
     * Get all shopping lists for the authenticated user.
     * 
     * @return List of shopping lists with their items
     */
    @GetMapping
    public ResponseEntity<List<ShoppingListDTO>> getShoppingLists() {
        return shoppingListService.getAllShoppingLists()
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.ok(List.of()));
    }

    /**
     * Create a custom shopping list without a meal plan.
     * 
     * @param request The shopping list request containing name and items
     * @return The created shopping list with generated ID
     */
    @PostMapping
    public ResponseEntity<ShoppingListDTO> createShoppingList(@Valid @RequestBody ShoppingListRequest request) {
        ShoppingListDTO createdList = shoppingListService.createCustomShoppingList(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdList);
    }

    /**
     * Generate a shopping list from a meal plan.
     * Automatically aggregates all ingredients from recipes in the meal plan.
     * 
     * @param mealPlanId The ID of the meal plan
     * @return The generated shopping list
     */
    @PostMapping("/from-meal-plan/{mealPlanId}")
    public ResponseEntity<ShoppingListDTO> createShoppingListFromMealPlan(@PathVariable Long mealPlanId) {
        ShoppingListDTO createdList = shoppingListService.createShoppingListFromMealPlan(mealPlanId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShoppingListDTO> getShoppingListById(@PathVariable Long id) {
        return shoppingListService.getShoppingListById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // toggle items checked status
    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<ShoppingListDTO> toggleItemCheckedStatus(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        
        return shoppingListService.toggleItemCheckedStatus(id, itemId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // add custom item to shopping list
    @PostMapping("/{id}/items")
    public ResponseEntity<ShoppingListDTO> addCustomItemToShoppingList(
            @PathVariable Long id,
            @Valid @RequestBody ShoppingListItemRequest request) {
        
        return shoppingListService.addCustomItemToShoppingList(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}

