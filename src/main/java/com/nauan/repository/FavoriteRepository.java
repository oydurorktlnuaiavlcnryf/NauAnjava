package com.nauan.repository;

import com.nauan.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    Optional<Favorite> findByRecipeIdAndUserId(int recipeId, int userId);

    List<Favorite> findByUserId(int userId);

    boolean existsByRecipeIdAndUserId(int recipeId, int userId);
}
