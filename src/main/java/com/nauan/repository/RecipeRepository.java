package com.nauan.repository;

import com.nauan.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Integer> {
    List<Recipe> findByStatusOrderByCreatedAtDesc(String status);
    List<Recipe> findByUserIdOrderByCreatedAtDesc(int userId);
    List<Recipe> findByStatus(String status);

    @Query("SELECT r FROM Recipe r WHERE r.status = 'APPROVED' AND " +
           "(LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Recipe> searchByKeyword(String keyword);

    @Query("SELECT r FROM Recipe r WHERE r.status = 'APPROVED' AND r.categoryId = :categoryId")
    List<Recipe> findByCategoryId(int categoryId);

    @Query("SELECT r FROM Recipe r WHERE r.status = 'APPROVED' AND r.userId != :userId ORDER BY r.createdAt DESC")
    List<Recipe> findSuggestions(int userId);

    long countByStatus(String status);
}
