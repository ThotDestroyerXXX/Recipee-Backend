package com.example.recipee.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.recipee.entity.ShoppingList;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {
    List<ShoppingList> findByUserId(Long userId);
}
