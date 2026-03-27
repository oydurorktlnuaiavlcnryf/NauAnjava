package com.nauan.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity @Table(name = "ratings")
public class Rating {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "recipe_id") private int recipeId;
    @Column(name = "user_id") private int userId;
    private int stars;
    @Column(name = "created_at", updatable = false) private Timestamp createdAt;
    @PrePersist protected void onCreate() { createdAt = new Timestamp(System.currentTimeMillis()); }

    public Rating() {}
    public Rating(int recipeId, int userId, int stars) { this.recipeId = recipeId; this.userId = userId; this.stars = stars; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = Math.max(1, Math.min(5, stars)); }
    public Timestamp getCreatedAt() { return createdAt; }
}
