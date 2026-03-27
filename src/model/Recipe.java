package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Recipe {
    private int id;
    private String title;
    private String description;
    private String imagePath;
    private int cookTimeMinutes;
    private String difficulty; // EASY, MEDIUM, HARD
    private int categoryId;
    private int userId;
    private String status; // PENDING, APPROVED, HIDDEN
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient fields (not directly in DB, loaded via joins/service)
    private String categoryName;
    private String authorName;
    private double avgRating;
    private int ratingCount;
    private List<Ingredient> ingredients = new ArrayList<>();
    private List<RecipeStep> steps = new ArrayList<>();

    public Recipe() {}

    public Recipe(String title, String description, int userId) {
        this.title = title;
        this.description = description;
        this.userId = userId;
        this.status = "APPROVED";
        this.difficulty = "MEDIUM";
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getCookTimeMinutes() { return cookTimeMinutes; }
    public void setCookTimeMinutes(int cookTimeMinutes) { this.cookTimeMinutes = cookTimeMinutes; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }

    public List<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(List<Ingredient> ingredients) { this.ingredients = ingredients; }

    public List<RecipeStep> getSteps() { return steps; }
    public void setSteps(List<RecipeStep> steps) { this.steps = steps; }

    @Override
    public String toString() { return title; }
}
