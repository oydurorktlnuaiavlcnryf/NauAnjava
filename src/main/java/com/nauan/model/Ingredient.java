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

    public Ingredient() {}
    public Ingredient(int recipeId, String name, String quantity, String unit) {
        this.recipeId = recipeId; this.name = name; this.quantity = quantity; this.unit = unit;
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
}
