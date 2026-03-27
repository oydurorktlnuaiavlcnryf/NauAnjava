package service;

import dao.*;
import model.*;
import java.sql.SQLException;
import java.util.List;

public class RecipeService {
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeStepDAO stepDAO = new RecipeStepDAO();
    private final RatingDAO ratingDAO = new RatingDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final ViewHistoryDAO viewHistoryDAO = new ViewHistoryDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ========== Recipe CRUD ==========
    public Recipe createRecipe(Recipe recipe, List<Ingredient> ingredients, List<RecipeStep> steps) throws SQLException {
        Recipe created = recipeDAO.create(recipe);
        if (ingredients != null && !ingredients.isEmpty()) {
            ingredientDAO.createAll(created.getId(), ingredients);
        }
        if (steps != null && !steps.isEmpty()) {
            stepDAO.createAll(created.getId(), steps);
        }
        return created;
    }

    public Recipe getRecipeDetail(int recipeId, int userId) throws SQLException {
        Recipe recipe = recipeDAO.findById(recipeId);
        if (recipe != null) {
            recipe.setIngredients(ingredientDAO.findByRecipeId(recipeId));
            recipe.setSteps(stepDAO.findByRecipeId(recipeId));
            if (userId > 0) {
                viewHistoryDAO.addView(recipeId, userId);
            }
        }
        return recipe;
    }

    public void updateRecipe(Recipe recipe, List<Ingredient> ingredients, List<RecipeStep> steps) throws SQLException {
        recipeDAO.update(recipe);
        ingredientDAO.deleteByRecipeId(recipe.getId());
        stepDAO.deleteByRecipeId(recipe.getId());
        if (ingredients != null && !ingredients.isEmpty()) {
            ingredientDAO.createAll(recipe.getId(), ingredients);
        }
        if (steps != null && !steps.isEmpty()) {
            stepDAO.createAll(recipe.getId(), steps);
        }
    }

    public void deleteRecipe(int recipeId) throws SQLException {
        recipeDAO.delete(recipeId);
    }

    // ========== Search & Filter ==========
    public List<Recipe> getAllRecipes() throws SQLException {
        return recipeDAO.findAll();
    }

    public List<Recipe> searchRecipes(String keyword, Integer categoryId, String difficulty, Integer maxTime) throws SQLException {
        return recipeDAO.findWithFilter(keyword, categoryId, difficulty, maxTime, "APPROVED");
    }

    public List<Recipe> getMyRecipes(int userId) throws SQLException {
        return recipeDAO.findByUserId(userId);
    }

    public List<Recipe> getSuggestions(int userId) throws SQLException {
        return recipeDAO.findSuggestions(userId, 10);
    }

    // ========== All recipes for admin ==========
    public List<Recipe> getAllRecipesAdmin(String status) throws SQLException {
        return recipeDAO.findWithFilter(null, null, null, null, status);
    }

    // ========== Ratings ==========
    public void rateRecipe(int recipeId, int userId, int stars) throws SQLException {
        ratingDAO.upsert(new Rating(recipeId, userId, stars));
    }

    public int getUserRating(int recipeId, int userId) throws SQLException {
        return ratingDAO.getUserRating(recipeId, userId);
    }

    // ========== Comments ==========
    public Comment addComment(int recipeId, int userId, String content) throws SQLException {
        return commentDAO.create(new Comment(recipeId, userId, content));
    }

    public List<Comment> getComments(int recipeId) throws SQLException {
        return commentDAO.findByRecipeId(recipeId);
    }

    public void deleteComment(int commentId) throws SQLException {
        commentDAO.delete(commentId);
    }

    // ========== Favorites ==========
    public void toggleFavorite(int recipeId, int userId) throws SQLException {
        favoriteDAO.toggle(recipeId, userId);
    }

    public boolean isFavorite(int recipeId, int userId) throws SQLException {
        return favoriteDAO.isFavorite(recipeId, userId);
    }

    public List<Integer> getFavoriteIds(int userId) throws SQLException {
        return favoriteDAO.getFavoriteRecipeIds(userId);
    }

    // ========== View History ==========
    public List<Integer> getViewHistory(int userId) throws SQLException {
        return viewHistoryDAO.getRecentViewedRecipeIds(userId, 20);
    }

    // ========== Categories ==========
    public List<Category> getCategories() throws SQLException {
        return categoryDAO.findAll();
    }

    // ========== Stats ==========
    public int getTotalRecipes() throws SQLException {
        return recipeDAO.countAll();
    }

    public int getTotalViews() throws SQLException {
        return viewHistoryDAO.countAll();
    }
}
