package com.nauan.repository;

import com.nauan.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
    Optional<Rating> findByRecipeIdAndUserId(int recipeId, int userId);
    @Query("SELECT COALESCE(AVG(r.stars), 0) FROM Rating r WHERE r.recipeId = :recipeId")
    double getAvgRating(int recipeId);
    long countByRecipeId(int recipeId);
}
