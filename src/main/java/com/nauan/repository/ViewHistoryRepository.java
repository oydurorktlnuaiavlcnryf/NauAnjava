package com.nauan.repository;

import com.nauan.model.ViewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ViewHistoryRepository extends JpaRepository<ViewHistory, Integer> {
    @Query(value = "SELECT recipe_id FROM view_history WHERE user_id = :userId GROUP BY recipe_id ORDER BY MAX(viewed_at) DESC", nativeQuery = true)
    List<Integer> findRecentRecipeIds(int userId);
}
