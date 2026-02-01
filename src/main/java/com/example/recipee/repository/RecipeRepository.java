package com.example.recipee.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.recipee.entity.Recipe;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    
    List<Recipe> findByUserId(Long userId);
    
    // Search recipes by name or description (case-insensitive)
    @Query("SELECT r FROM Recipe r WHERE r.user.id = :userId AND " +
           "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Recipe> searchByUserIdAndQuery(@Param("userId") Long userId, @Param("query") String query);
    
    // Fetch single recipe with ingredients eagerly loaded
    @Query("SELECT r FROM Recipe r " +
           "LEFT JOIN FETCH r.recipeIngredients ri " +
           "LEFT JOIN FETCH ri.ingredient " +
           "WHERE r.id = :id")
    Recipe findByIdWithIngredients(@Param("id") Long id);
    
    // Fetch recipes with ingredients eagerly loaded
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "LEFT JOIN FETCH r.recipeIngredients ri " +
           "LEFT JOIN FETCH ri.ingredient " +
           "WHERE r.id IN :recipeIds")
    List<Recipe> findByIdInWithIngredients(@Param("recipeIds") List<Long> recipeIds);
}
