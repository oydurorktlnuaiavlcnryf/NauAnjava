package com.nauan.model;

import jakarta.persistence.*;

@Entity @Table(name = "ingredients")
public class Ingredient {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "recipe_id") private int recipeId;
    private String name;
    private String quantity = "";
    private String unit = "";
    @Column(columnDefinition = "double default 0") private double calories = 0;
    @Column(columnDefinition = "double default 0") private double protein = 0;
    @Column(columnDefinition = "double default 0") private double carbs = 0;
    @Column(columnDefinition = "double default 0") private double fat = 0;

    public Ingredient() {}
    public Ingredient(int recipeId, String name, String quantity, String unit) {
        this.recipeId = recipeId; this.name = name; this.quantity = quantity; this.unit = unit;
    }
    public Ingredient(int recipeId, String name, String quantity, String unit, double calories, double protein, double carbs, double fat) {
        this.recipeId = recipeId; this.name = name; this.quantity = quantity; this.unit = unit;
        this.calories = calories; this.protein = protein; this.carbs = carbs; this.fat = fat;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }
}
