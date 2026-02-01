package com.example.recipee.service;

import java.util.List;
import java.util.Optional;

import com.example.recipee.dto.request.ShoppingListItemRequest;
import com.example.recipee.dto.request.ShoppingListRequest;
import com.example.recipee.dto.response.ShoppingListDTO;

public interface ShoppingListService {
    Optional<List<ShoppingListDTO>> getAllShoppingLists();
    ShoppingListDTO createCustomShoppingList(ShoppingListRequest request);
    ShoppingListDTO createShoppingListFromMealPlan(Long mealPlanId);
    Optional<ShoppingListDTO> getShoppingListById(Long id);
    Optional<ShoppingListDTO> toggleItemCheckedStatus(Long shoppingListId, Long itemId);
    Optional<ShoppingListDTO> addCustomItemToShoppingList(Long id, ShoppingListItemRequest request);
}
