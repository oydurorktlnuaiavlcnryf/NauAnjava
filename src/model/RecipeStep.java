package model;

public class RecipeStep {
    private int id;
    private int recipeId;
    private int stepNumber;
    private String description;
    private String imagePath;

    public RecipeStep() {}

    public RecipeStep(int recipeId, int stepNumber, String description) {
        this.recipeId = recipeId;
        this.stepNumber = stepNumber;
        this.description = description;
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

    @Override
    public String toString() { return "Bước " + stepNumber + ": " + description; }
}
