package com.nauan.model;

import jakarta.persistence.*;

@Entity @Table(name = "recipe_steps")
public class RecipeStep {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "recipe_id") private int recipeId;
    @Column(name = "step_number") private int stepNumber;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(name = "image_path") private String imagePath = "";

    public RecipeStep() {}
    public RecipeStep(int recipeId, int stepNumber, String description) {
        this.recipeId = recipeId; this.stepNumber = stepNumber; this.description = description;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }
    public int getStepNumber() { return stepNumber; }
    public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
