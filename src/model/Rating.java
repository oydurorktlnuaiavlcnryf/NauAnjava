package model;

import java.sql.Timestamp;

public class Rating {
    private int id;
    private int recipeId;
    private int userId;
    private int stars;
    private Timestamp createdAt;

    public Rating() {}

    public Rating(int recipeId, int userId, int stars) {
        this.recipeId = recipeId;
        this.userId = userId;
        this.stars = stars;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = Math.max(1, Math.min(5, stars)); }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
