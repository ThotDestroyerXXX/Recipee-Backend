package com.example.recipee.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.recipee.dto.request.IngredientRequest;
import com.example.recipee.dto.response.IngredientDTO;
import com.example.recipee.entity.Ingredient;
import com.example.recipee.entity.User;
import com.example.recipee.mapper.IngredientMapper;
import com.example.recipee.repository.IngredientRepository;
import com.example.recipee.security.CustomUserDetails;
import com.example.recipee.service.IngredientService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private final IngredientMapper ingredientMapper;

    private final IngredientRepository ingredientRepository;

    @Override
    public Optional<List<IngredientDTO>> getAllIngredients() {
        User user = getCurrentUser();

        List<Ingredient> ingredients = ingredientRepository.findByUserId(user.getId());

        // use ingredient mapper to convert to DTOs
        return Optional.of(ingredientMapper.toDTOList(ingredients));
    }

    @Override
    public Optional<IngredientDTO> getIngredientById(Long id) {
        User user = getCurrentUser();

        Optional<Ingredient> ingredient = ingredientRepository.findByIdAndUserId(id, user.getId());
        return ingredient.map(ingredientMapper::toDTO);
    }

    @Override
    public IngredientDTO createIngredient(IngredientRequest ingredientRequest) {
        User user = getCurrentUser();
        Ingredient ingredient = new Ingredient();
        ingredient.setName(ingredientRequest.getName());
        ingredient.setUser(user);

        Ingredient savedIngredient = ingredientRepository.save(ingredient);
        return ingredientMapper.toDTO(savedIngredient);
    }

    @Override
    public Optional<IngredientDTO> updateIngredient(Long id, IngredientRequest ingredientRequest) {
        User user = getCurrentUser();

        Optional<Ingredient> existingIngredientOpt = ingredientRepository.findByIdAndUserId(id, user.getId());
        if (existingIngredientOpt.isPresent()) {
            Ingredient existingIngredient = existingIngredientOpt.get();
            existingIngredient.setName(ingredientRequest.getName());

            Ingredient updatedIngredient = ingredientRepository.save(existingIngredient);
            return Optional.of(ingredientMapper.toDTO(updatedIngredient));
        }
        return Optional.empty();
    }

    @Override
    public boolean deleteIngredient(Long id) {
        User user = getCurrentUser();

        Optional<Ingredient> existingIngredientOpt = ingredientRepository.findByIdAndUserId(id, user.getId());
        if (existingIngredientOpt.isPresent()) {
            ingredientRepository.deleteById(id);
            return true;
        }
        return false;
    }


    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUser();
        }
        
        throw new IllegalStateException("User not authenticated");
    }
    
}
