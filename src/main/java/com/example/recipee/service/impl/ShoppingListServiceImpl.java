package com.example.recipee.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.recipee.dto.request.ShoppingListItemRequest;
import com.example.recipee.dto.request.ShoppingListRequest;
import com.example.recipee.dto.response.ShoppingListDTO;
import com.example.recipee.dto.response.ShoppingListItemDTO;
import com.example.recipee.entity.Ingredient;
import com.example.recipee.entity.MealPlan;
import com.example.recipee.entity.ShoppingList;
import com.example.recipee.entity.ShoppingListItem;
import com.example.recipee.entity.User;
import com.example.recipee.repository.IngredientRepository;
import com.example.recipee.repository.MealPlanRepository;
import com.example.recipee.repository.ShoppingListRepository;
import com.example.recipee.security.CustomUserDetails;
import com.example.recipee.service.ShoppingListService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShoppingListServiceImpl implements ShoppingListService {

    private final ShoppingListRepository shoppingListRepository;
    private final IngredientRepository ingredientRepository;
    private final MealPlanRepository mealPlanRepository;
    private final com.example.recipee.repository.RecipeRepository recipeRepository;
    
    /**
     * Retrieves all shopping lists for the authenticated user.
     * 
     * @return Optional containing list of ShoppingListDTO, or empty Optional
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<List<ShoppingListDTO>> getAllShoppingLists() {
        Long userId = getCurrentUser().getId();

        List<ShoppingListDTO> shoppingListDTOs = shoppingListRepository.findByUserId(userId)
            .stream()
            .map(this::convertToDTO)
            .toList();
        
        return Optional.of(shoppingListDTOs);
    }

    /**
     * Creates a custom shopping list without a meal plan association.
     * 
     * Flow:
     * 1. Get authenticated user from security context
     * 2. Validate request has a name
     * 3. Prepare items from request
     * 4. Delegate to common creation method
     * 
     * @param request The shopping list creation request
     * @return ShoppingListDTO with the created shopping list
     * @throws IllegalArgumentException if ingredient not found or doesn't belong to user
     * @throws IllegalStateException if user not authenticated
     */
    @Override
    @Transactional
    public ShoppingListDTO createCustomShoppingList(ShoppingListRequest request) {
        User currentUser = getCurrentUser();

        // Prepare items from request
        List<ShoppingListItemRequest> itemRequests = request.getItems() != null 
            ? request.getItems() 
            : new ArrayList<>();

        // Delegate to common creation method
        return createAndSaveShoppingList(
            currentUser,
            request.getName(),
            itemRequests,
            null, // No meal plan for custom lists
            request.getWeekStartDate()
        );
    }

    /**
     * Creates a shopping list from a meal plan.
     * Aggregates all ingredients from all recipes in the meal plan.
     * 
     * Flow:
     * 1. Get authenticated user
     * 2. Fetch and validate meal plan ownership
     * 3. Check if shopping list already exists for this meal plan
     * 4. Extract all ingredients from meal plan recipes
     * 5. Aggregate quantities for duplicate ingredients
     * 6. Delegate to common creation method
     * 
     * @param mealPlanId The ID of the meal plan
     * @return ShoppingListDTO with the generated shopping list
     * @throws IllegalArgumentException if meal plan not found or doesn't belong to user
     */
    @Override
    @Transactional
    public ShoppingListDTO createShoppingListFromMealPlan(Long mealPlanId) {
        User currentUser = getCurrentUser();

        // Fetch and validate meal plan ownership
        MealPlan mealPlan = findAndValidateMealPlanOwnership(mealPlanId, currentUser.getId());

        // Check if shopping list already exists for this meal plan
        if (mealPlan.getShoppingList() != null) {
            throw new IllegalArgumentException("Shopping list already exists for this meal plan");
        }

        // Extract and aggregate ingredients from all recipes in the meal plan
        List<ShoppingListItemRequest> aggregatedItems = aggregateIngredientsFromMealPlan(mealPlan);

        // Generate name from week start date
        String listName = "Shopping List - Week of " + mealPlan.getWeekStartDate().toLocalDate();

        // Delegate to common creation method
        return createAndSaveShoppingList(
            currentUser,
            listName,
            aggregatedItems,
            mealPlan,
            mealPlan.getWeekStartDate()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ShoppingListDTO> getShoppingListById(Long id) {
        User currentUser = getCurrentUser();

        return shoppingListRepository.findById(id)
            .filter(shoppingList -> shoppingList.getUser().getId().equals(currentUser.getId()))
            .map(this::convertToDTO);
    }

    @Override
    @Transactional
    public Optional<ShoppingListDTO> toggleItemCheckedStatus(Long shoppingListId, Long itemId) {
        User currentUser = getCurrentUser();

        // Fetch shopping list and validate ownership
        ShoppingList shoppingList = shoppingListRepository.findById(shoppingListId)
            .orElseThrow(() -> new IllegalArgumentException("Shopping list not found with id: " + shoppingListId));

        if (!shoppingList.getUser().getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Shopping list does not belong to the current user");
        }

        // Find the item within the shopping list
        ShoppingListItem item = shoppingList.getShoppingListItems().stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Item not found in shopping list with id: " + itemId));

        // Toggle the checked status
        item.setIsChecked(!item.getIsChecked());

        // Save the updated shopping list (cascade will save the item)
        ShoppingList updatedList = shoppingListRepository.save(shoppingList);

        return Optional.of(convertToDTO(updatedList));
    }

    @Override
    @Transactional
    public Optional<ShoppingListDTO> addCustomItemToShoppingList(Long shoppingListId, ShoppingListItemRequest request) {
        User currentUser = getCurrentUser();

        // Fetch shopping list and validate ownership
        ShoppingList shoppingList = shoppingListRepository.findById(shoppingListId)
            .orElseThrow(() -> new IllegalArgumentException("Shopping list not found with id: " + shoppingListId));

        if (!shoppingList.getUser().getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Shopping list does not belong to the current user");
        }

        // Create the shopping list item
        ShoppingListItem newItem = createShoppingListItem(shoppingList, currentUser.getId(), request);

        // Add the new item to the shopping list
        shoppingList.getShoppingListItems().add(newItem);

        // Save the updated shopping list (cascade will save the new item)
        ShoppingList updatedList = shoppingListRepository.save(shoppingList);

        return Optional.of(convertToDTO(updatedList));
    }

    // ===================== Helper Methods =====================

    /**
     * Common method to create and save a shopping list.
     * Handles the core logic shared between custom and meal plan-based shopping lists.
     * 
     * @param user The user creating the shopping list
     * @param name The name of the shopping list
     * @param itemRequests The list of items to add
     * @param mealPlan The associated meal plan (can be null for custom lists)
     * @param weekStartDate The week start date (can be null)
     * @return ShoppingListDTO with the created shopping list
     */
    private ShoppingListDTO createAndSaveShoppingList(
            User user,
            String name,
            List<ShoppingListItemRequest> itemRequests,
            MealPlan mealPlan,
            java.time.LocalDateTime weekStartDate) {

        // Create the shopping list entity
        ShoppingList shoppingList = ShoppingList.builder()
            .name(name)
            .user(user)
            .weekStartDate(weekStartDate)
            .mealPlan(mealPlan)
            .shoppingListItems(new ArrayList<>())
            .build();

        // Process shopping list items if provided
        if (itemRequests != null && !itemRequests.isEmpty()) {
            List<ShoppingListItem> items = itemRequests.stream()
                .map(itemRequest -> createShoppingListItem(shoppingList, user.getId(), itemRequest))
                .toList();
            
            shoppingList.getShoppingListItems().addAll(items);
        }

        // Save the shopping list (cascade will save items)
        ShoppingList savedShoppingList = shoppingListRepository.save(shoppingList);

        return convertToDTO(savedShoppingList);
    }

    /**
     * Aggregates ingredients from all recipes in a meal plan.
     * Combines duplicate ingredients by summing their quantities.
     * Uses two-step fetching to avoid MultipleBagFetchException.
     * 
     * @param mealPlan The meal plan to extract ingredients from
     * @return List of aggregated shopping list item requests
     */
    private List<ShoppingListItemRequest> aggregateIngredientsFromMealPlan(MealPlan mealPlan) {
        // Step 1: Extract recipe IDs from meal plan items
        List<Long> recipeIds = mealPlan.getMealPlanItems().stream()
            .map(mpi -> mpi.getRecipe().getId())
            .distinct()
            .toList();

        // Step 2: Fetch recipes with ingredients eagerly loaded
        var recipesWithIngredients = recipeRepository.findByIdInWithIngredients(recipeIds);
        
        // Create a map for quick recipe lookup
        Map<Long, com.example.recipee.entity.Recipe> recipeMap = new HashMap<>();
        recipesWithIngredients.forEach(recipe -> recipeMap.put(recipe.getId(), recipe));

        // Map to aggregate: key = "ingredientId:unit", value = {ingredientId, quantity, unit}
        Map<String, AggregatedIngredient> aggregatedMap = new HashMap<>();

        // Iterate through all meal plan items
        mealPlan.getMealPlanItems().forEach(mealPlanItem -> {
            var recipe = recipeMap.get(mealPlanItem.getRecipe().getId());
            if (recipe == null) return; // Skip if recipe not found
            
            var servings = mealPlanItem.getServings();
            var recipeServings = recipe.getServings();

            // Calculate serving multiplier
            double multiplier = recipeServings > 0 ? (double) servings / recipeServings : 1.0;

            // Process each ingredient in the recipe
            recipe.getRecipeIngredients().forEach(recipeIngredient -> {
                Long ingredientId = recipeIngredient.getIngredient().getId();
                String unit = recipeIngredient.getUnit() != null ? recipeIngredient.getUnit() : "unit";
                double adjustedQuantity = recipeIngredient.getQuantity() * multiplier;

                // Create composite key
                String key = ingredientId + ":" + unit;

                // Aggregate quantities
                aggregatedMap.merge(
                    key,
                    new AggregatedIngredient(ingredientId, adjustedQuantity, unit),
                    (existing, newItem) -> {
                        existing.quantity += newItem.quantity;
                        return existing;
                    }
                );
            });
        });

        // Convert map to list of requests
        return aggregatedMap.values().stream()
            .map(agg -> ShoppingListItemRequest.builder()
                .ingredientId(agg.ingredientId)
                .quantity(agg.quantity)
                .unit(agg.unit)
                .isChecked(false)
                .build())
            .toList();
    }

    /**
     * Finds a meal plan by ID and validates it belongs to the specified user.
     * Uses eager fetching to load meal plan items and recipes.
     * 
     * @param mealPlanId The ID of the meal plan
     * @param userId The ID of the user who should own the meal plan
     * @return The validated MealPlan entity with relationships loaded
     * @throws IllegalArgumentException if meal plan not found or doesn't belong to user
     */
    private MealPlan findAndValidateMealPlanOwnership(Long mealPlanId, Long userId) {
        MealPlan mealPlan = mealPlanRepository.findByIdWithMealPlanItems(mealPlanId)
            .orElseThrow(() -> new IllegalArgumentException("Meal plan not found with id: " + mealPlanId));
        
        if (!mealPlan.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Meal plan does not belong to the current user");
        }
        
        return mealPlan;
    }

    /**
     * Creates a ShoppingListItem from a request DTO.
     * 
     * @param shoppingList The parent shopping list
     * @param userId The ID of the user creating the item
     * @param request The item request containing ingredient ID, quantity, and unit
     * @return The created ShoppingListItem entity
     * @throws IllegalArgumentException if ingredient not found or doesn't belong to user
     */
    private ShoppingListItem createShoppingListItem(
            ShoppingList shoppingList, 
            Long userId, 
            ShoppingListItemRequest request) {
        
        // Validate ingredient exists and belongs to user
        Ingredient ingredient = ingredientRepository.findByIdAndUserId(request.getIngredientId(), userId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Ingredient not found with id: " + request.getIngredientId() 
                + " or does not belong to the current user"));

        return ShoppingListItem.builder()
            .shoppingList(shoppingList)
            .ingredient(ingredient)
            .quantity(request.getQuantity())
            .unit(request.getUnit())
            .isChecked(request.getIsChecked() != null)
            .build();
    }

    /**
     * Converts a ShoppingList entity to ShoppingListDTO.
     * 
     * @param shoppingList The entity to convert
     * @return The DTO representation
     */
    private ShoppingListDTO convertToDTO(ShoppingList shoppingList) {
        return ShoppingListDTO.builder()
            .id(shoppingList.getId())
            .name(shoppingList.getName())
            .weekStartDate(shoppingList.getWeekStartDate())
            .items(shoppingList.getShoppingListItems().stream()
                .map(this::convertItemToDTO)
                .toList())
            .build();
    }

    /**
     * Converts a ShoppingListItem entity to ShoppingListItemDTO.
     * 
     * @param item The entity to convert
     * @return The DTO representation
     */
    private ShoppingListItemDTO convertItemToDTO(ShoppingListItem item) {
        return ShoppingListItemDTO.builder()
            .id(item.getId())
            .ingredientId(item.getIngredient().getId())
            .ingredientName(item.getIngredient().getName())
            .quantity(item.getQuantity())
            .unit(item.getUnit())
            .isChecked(item.getIsChecked())
            .build();
    }

    /**
     * Gets the currently authenticated user from Spring Security context.
     * 
     * @return The authenticated User entity
     * @throws IllegalStateException if user is not authenticated
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUser();
        }
        
        throw new IllegalStateException("User not authenticated");
    }

    /**
     * Inner class to hold aggregated ingredient data during meal plan processing.
     */
    private static class AggregatedIngredient {
        Long ingredientId;
        Double quantity;
        String unit;

        AggregatedIngredient(Long ingredientId, Double quantity, String unit) {
            this.ingredientId = ingredientId;
            this.quantity = quantity;
            this.unit = unit;
        }
    }
}
