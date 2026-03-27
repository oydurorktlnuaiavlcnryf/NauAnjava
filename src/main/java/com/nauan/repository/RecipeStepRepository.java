package com.nauan.repository;

import com.nauan.model.RecipeStep;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecipeStepRepository extends JpaRepository<RecipeStep, Integer> {
    List<RecipeStep> findByRecipeIdOrderByStepNumber(int recipeId);
    void deleteByRecipeId(int recipeId);
}
