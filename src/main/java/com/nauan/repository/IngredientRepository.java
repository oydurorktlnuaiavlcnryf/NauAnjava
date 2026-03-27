package com.nauan.repository;

import com.nauan.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Integer> {
    List<Ingredient> findByRecipeIdOrderById(int recipeId);
    void deleteByRecipeId(int recipeId);
}
