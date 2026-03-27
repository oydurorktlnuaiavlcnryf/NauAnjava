package com.nauan.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity @Table(name = "favorites")
public class Favorite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "recipe_id") private int recipeId;
    @Column(name = "user_id") private int userId;
    @Column(name = "created_at", updatable = false) private Timestamp createdAt;
    @PrePersist protected void onCreate() { createdAt = new Timestamp(System.currentTimeMillis()); }

    public Favorite() {}
    public int getId() { return id; }
    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}
