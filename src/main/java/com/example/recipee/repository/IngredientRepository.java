package com.example.recipee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.recipee.entity.Ingredient;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    
    /**
     * Find all ingredients belonging to a specific user.
     * 
     * @param userId The ID of the user
     * @return List of ingredients owned by the user
     */
    List<Ingredient> findByUserId(Long userId);
    
    /**
     * Find an ingredient by ID and user ID for ownership validation.
     * 
     * @param id The ingredient ID
     * @param userId The user ID
     * @return Optional containing the ingredient if found and owned by user
     */
    Optional<Ingredient> findByIdAndUserId(Long id, Long userId);
    
    /**
     * Check if an ingredient exists with the given name for a specific user.
     * 
     * @param name The ingredient name
     * @param userId The user ID
     * @return true if ingredient exists, false otherwise
     */
    boolean existsByNameAndUserId(String name, Long userId);
}
