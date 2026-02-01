package com.example.recipee.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.recipee.dto.request.MealPlanItemRequest;
import com.example.recipee.dto.request.MealPlanRequest;
import com.example.recipee.dto.request.MoveMealPlanItemRequest;
import com.example.recipee.dto.response.MealPlanDTO;
import com.example.recipee.dto.response.MealPlanItemDTO;
import com.example.recipee.entity.MealPlan;
import com.example.recipee.entity.MealPlanItem;
import com.example.recipee.entity.Recipe;
import com.example.recipee.entity.User;
import com.example.recipee.mapper.MealPlanMapper;
import com.example.recipee.repository.MealPlanItemRepository;
import com.example.recipee.repository.MealPlanRepository;
import com.example.recipee.repository.RecipeRepository;
import com.example.recipee.security.CustomUserDetails;
import com.example.recipee.service.MealPlanService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {

    private static final int DEFAULT_SERVINGS = 1;

    private final MealPlanMapper mealPlanMapper;
    private final MealPlanRepository mealPlanRepository;
    private final MealPlanItemRepository mealPlanItemRepository;
    private final RecipeRepository recipeRepository;
    
    /**
     * Creates a new meal plan for the authenticated user.
     * 
     * Flow:
     * 1. Retrieve the currently authenticated user from SecurityContext
     * 2. Validate that no meal plan exists for the given week (prevents duplicates)
     * 3. Create a new MealPlan entity with the user and week start date
     * 4. If meal plan items are provided:
     *    - Iterate through each item request
     *    - Fetch and validate each recipe exists and belongs to the user
     *    - Create MealPlanItem entities linking the meal plan to recipes
     *    - Set meal details (date, meal type, servings)
     * 5. Save the meal plan (cascade saves all items automatically)
     * 6. Convert the saved entity to DTO and return
     * 
     * @param request The meal plan request containing week start date and optional meal items
     * @return MealPlanDTO with the created meal plan and all its items
     * @throws IllegalArgumentException if meal plan already exists for the week or recipe validation fails
     * @throws IllegalStateException if user is not authenticated
     */
    @Override
    @Transactional
    public MealPlanDTO createMealPlan(MealPlanRequest request) {
        User user = getCurrentUser();
        // 2. Check if meal plan already exists for this week
        if (mealPlanRepository.existsByUserIdAndWeekStartDate(user.getId(), request.getWeekStartDate())) {
            throw new IllegalArgumentException("Meal plan already exists for this week");
        }
        
        // 3. Create the meal plan entity
        MealPlan mealPlan = MealPlan.builder()
            .user(user)
            .weekStartDate(request.getWeekStartDate())
            .mealPlanItems(new ArrayList<>())
            .build();
        
        // 4. Process meal plan items if provided
        if (request.getMealPlanItems() != null && !request.getMealPlanItems().isEmpty()) {
            List<MealPlanItem> items = request.getMealPlanItems().stream()
                .map(itemRequest -> createMealPlanItemFromRequest(mealPlan, user.getId(), itemRequest))
                .toList();
            
            mealPlan.setMealPlanItems(items);
        }
        
        // 5. Save the meal plan (cascade will save items)
        MealPlan savedMealPlan = mealPlanRepository.save(mealPlan);
        
        // 6. Convert to DTO and return
        return mealPlanMapper.toDTO(savedMealPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MealPlanDTO> getMealPlanForWeek(LocalDateTime weekStartDate) {
        Long userId = getCurrentUser().getId();
        // return empty if not found
        return mealPlanRepository.findByUserIdAndWeekStartDate(userId, weekStartDate)
            .map(mealPlanMapper::toDTO);
    }

    @Override
    @Transactional
    public void deleteMealPlan(Long mealPlanId) {
        Long userId = getCurrentUser().getId();
        MealPlan mealPlan = findAndValidateMealPlanOwnership(mealPlanId, userId);
        mealPlanRepository.delete(mealPlan);
    }

    @Override
    @Transactional
    public MealPlanItemDTO addMealItem(MealPlanItemRequest request) {
        Long userId = getCurrentUser().getId();
        MealPlan mealPlan = findAndValidateMealPlanOwnership(request.getMealPlanId(), userId);
        MealPlanItem item = createMealPlanItemFromRequest(mealPlan, userId, request);

        mealPlan.getMealPlanItems().add(item);
        mealPlanRepository.save(mealPlan);

        return mealPlanMapper.toMealPlanItemDTO(item);
    }

    @Override
    @Transactional
    public MealPlanItemDTO updateMealItem(Long mealPlanItemId, MealPlanItemRequest request) {
        Long userId = getCurrentUser().getId();
        MealPlanItem item = findAndValidateMealPlanItemOwnership(mealPlanItemId, userId);
        Recipe recipe = findAndValidateRecipeOwnership(request.getRecipeId(), userId);

        item.setRecipe(recipe);
        item.setDate(request.getDate());
        item.setMealType(request.getMealType());
        item.setServings(getServingsOrDefault(request.getServings()));

        mealPlanItemRepository.save(item);

        return mealPlanMapper.toMealPlanItemDTO(item);
    }

    @Override
    @Transactional
    public void deleteMealPlanItem(Long mealPlanItemId) {
        Long userId = getCurrentUser().getId();
        MealPlanItem item = findAndValidateMealPlanItemOwnership(mealPlanItemId, userId);
        mealPlanItemRepository.delete(item);
    }

    @Override
    @Transactional
    public MealPlanItemDTO moveMealItem(Long mealPlanItemId, MoveMealPlanItemRequest request) {
        Long userId = getCurrentUser().getId();
        MealPlanItem item = findAndValidateMealPlanItemOwnership(mealPlanItemId, userId);
        item.setDate(request.getNewDate());
        mealPlanItemRepository.save(item);

        return mealPlanMapper.toMealPlanItemDTO(item);
    }

    // ================ Private Helper Methods ===================

    /**
     * Finds a meal plan by ID and validates it belongs to the specified user.
     * 
     * @param mealPlanId The ID of the meal plan
     * @param userId The ID of the user who should own the meal plan
     * @return The validated MealPlan entity
     * @throws IllegalArgumentException if meal plan not found or doesn't belong to user
     */
    private MealPlan findAndValidateMealPlanOwnership(Long mealPlanId, Long userId) {
        MealPlan mealPlan = mealPlanRepository.findById(mealPlanId)
            .orElseThrow(() -> new IllegalArgumentException("Meal plan not found with id: " + mealPlanId));
        
        validateOwnership(mealPlan.getUser().getId(), userId, "Meal plan");
        return mealPlan;
    }

    /**
     * Finds a meal plan item by ID and validates it belongs to the specified user.
     * 
     * @param mealPlanItemId The ID of the meal plan item
     * @param userId The ID of the user who should own the meal plan item
     * @return The validated MealPlanItem entity
     * @throws IllegalArgumentException if item not found or doesn't belong to user
     */
    private MealPlanItem findAndValidateMealPlanItemOwnership(Long mealPlanItemId, Long userId) {
        MealPlanItem item = mealPlanItemRepository.findById(mealPlanItemId)
            .orElseThrow(() -> new IllegalArgumentException("Meal plan item not found with id: " + mealPlanItemId));
        
        validateOwnership(item.getMealPlan().getUser().getId(), userId, "Meal plan item");
        return item;
    }

    /**
     * Finds a recipe by ID and validates it belongs to the specified user.
     * 
     * @param recipeId The ID of the recipe
     * @param userId The ID of the user who should own the recipe
     * @return The validated Recipe entity
     * @throws IllegalArgumentException if recipe not found or doesn't belong to user
     */
    private Recipe findAndValidateRecipeOwnership(Long recipeId, Long userId) {
        Recipe recipe = recipeRepository.findById(recipeId)
            .orElseThrow(() -> new IllegalArgumentException("Recipe not found with id: " + recipeId));
        
        validateOwnership(recipe.getUser().getId(), userId, "Recipe");
        return recipe;
    }

    /**
     * Validates that a resource belongs to the specified user.
     * 
     * @param ownerId The ID of the resource owner
     * @param userId The ID of the user attempting to access the resource
     * @param resourceName The name of the resource for error messaging
     * @throws IllegalArgumentException if the resource doesn't belong to the user
     */
    private void validateOwnership(Long ownerId, Long userId, String resourceName) {
        if (!ownerId.equals(userId)) {
            throw new IllegalArgumentException(resourceName + " does not belong to the current user");
        }
    }

    /**
     * Creates a MealPlanItem entity from a request DTO.
     * 
     * @param mealPlan The meal plan to which the item belongs
     * @param userId The ID of the user creating the item
     * @param request The meal plan item request
     * @return The created MealPlanItem entity
     */
    private MealPlanItem createMealPlanItemFromRequest(MealPlan mealPlan, Long userId, MealPlanItemRequest request) {
        Recipe recipe = findAndValidateRecipeOwnership(request.getRecipeId(), userId);
        
        return MealPlanItem.builder()
            .mealPlan(mealPlan)
            .recipe(recipe)
            .date(request.getDate())
            .mealType(request.getMealType())
            .servings(getServingsOrDefault(request.getServings()))
            .build();
    }

    /**
     * Returns the provided servings value or the default if null.
     * 
     * @param servings The requested servings (may be null)
     * @return The servings value or DEFAULT_SERVINGS if null
     */
    private int getServingsOrDefault(Integer servings) {
        return servings != null ? servings : DEFAULT_SERVINGS;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUser();
        }
        
        throw new IllegalStateException("User not authenticated");
    }
}

