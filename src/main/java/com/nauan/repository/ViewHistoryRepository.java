package com.nauan.repository;

import com.nauan.model.ViewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ViewHistoryRepository extends JpaRepository<ViewHistory, Integer> {
    @Query("SELECT DISTINCT v.recipeId FROM ViewHistory v WHERE v.userId = :userId ORDER BY v.viewedAt DESC")
    List<Integer> findRecentRecipeIds(int userId);
}
