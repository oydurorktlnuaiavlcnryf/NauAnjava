package com.nauan.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity @Table(name = "view_history")
public class ViewHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "recipe_id") private int recipeId;
    @Column(name = "user_id") private int userId;
    @Column(name = "viewed_at", updatable = false) private Timestamp viewedAt;
    @PrePersist protected void onCreate() { viewedAt = new Timestamp(System.currentTimeMillis()); }

    public ViewHistory() {}
    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}
