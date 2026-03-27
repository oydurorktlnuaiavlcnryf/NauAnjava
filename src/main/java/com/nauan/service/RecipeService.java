package com.nauan.service;

import com.nauan.model.*;
import com.nauan.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecipeService {
    @Autowired private RecipeRepository recipeRepo;
    @Autowired private IngredientRepository ingredientRepo;
    @Autowired private RecipeStepRepository stepRepo;
    @Autowired private RatingRepository ratingRepo;
    @Autowired private CommentRepository commentRepo;
    @Autowired private FavoriteRepository favoriteRepo;
    @Autowired private ViewHistoryRepository viewHistoryRepo;
    @Autowired private CategoryRepository categoryRepo;
    @Autowired private UserRepository userRepo;

    // ========== Recipe CRUD ==========
    @Transactional
    public Recipe createRecipe(Recipe recipe, List<Ingredient> ingredients, List<RecipeStep> steps) {
        Recipe saved = recipeRepo.save(recipe);
        if (ingredients != null) {
            ingredients.forEach(i -> i.setRecipeId(saved.getId()));
            ingredientRepo.saveAll(ingredients);
        }
        if (steps != null) {
            steps.forEach(s -> s.setRecipeId(saved.getId()));
            stepRepo.saveAll(steps);
        }
        return saved;
    }

    public Recipe getRecipeDetail(int recipeId) {
        Recipe recipe = recipeRepo.findById(recipeId).orElse(null);
        if (recipe != null) enrichRecipe(recipe);
        return recipe;
    }

    @Transactional
    public void updateRecipe(Recipe recipe, List<Ingredient> ingredients, List<RecipeStep> steps) {
        recipeRepo.save(recipe);
        if (ingredients != null) {
            ingredientRepo.deleteByRecipeId(recipe.getId());
            ingredients.forEach(i -> i.setRecipeId(recipe.getId()));
            ingredientRepo.saveAll(ingredients);
        }
        if (steps != null) {
            stepRepo.deleteByRecipeId(recipe.getId());
            steps.forEach(s -> s.setRecipeId(recipe.getId()));
            stepRepo.saveAll(steps);
        }
    }

    @Transactional
    public void deleteRecipe(int recipeId) { recipeRepo.deleteById(recipeId); }

    // ========== Search & List ==========
    public List<Recipe> getAllApproved() {
        List<Recipe> recipes = recipeRepo.findByStatusOrderByCreatedAtDesc("APPROVED");
        recipes.forEach(this::enrichRecipe);
        return recipes;
    }

    public List<Recipe> search(String keyword, Integer categoryId, String difficulty) {
        List<Recipe> recipes;
        if (keyword != null && !keyword.isBlank()) {
            recipes = recipeRepo.searchByKeyword(keyword);
        } else if (categoryId != null && categoryId > 0) {
            recipes = recipeRepo.findByCategoryId(categoryId);
        } else {
            recipes = recipeRepo.findByStatusOrderByCreatedAtDesc("APPROVED");
        }
        if (difficulty != null && !difficulty.isBlank()) {
            recipes = recipes.stream().filter(r -> difficulty.equals(r.getDifficulty())).collect(Collectors.toList());
        }
        recipes.forEach(this::enrichRecipe);
        return recipes;
    }

    public List<Recipe> getMyRecipes(int userId) {
        List<Recipe> recipes = recipeRepo.findByUserIdOrderByCreatedAtDesc(userId);
        recipes.forEach(this::enrichRecipe);
        return recipes;
    }

    public List<Recipe> getSuggestions(int userId) {
        List<Recipe> recipes = recipeRepo.findSuggestions(userId);
        recipes.forEach(this::enrichRecipe);
        return recipes.stream().limit(10).collect(Collectors.toList());
    }

    public List<Recipe> getByStatus(String status) {
        List<Recipe> recipes = recipeRepo.findByStatus(status);
        recipes.forEach(this::enrichRecipe);
        return recipes;
    }

    // ========== Ratings ==========
    public void rateRecipe(int recipeId, int userId, int stars) {
        Optional<Rating> existing = ratingRepo.findByRecipeIdAndUserId(recipeId, userId);
        Rating rating = existing.orElse(new Rating(recipeId, userId, stars));
        rating.setStars(stars);
        ratingRepo.save(rating);
    }

    public int getUserRating(int recipeId, int userId) {
        return ratingRepo.findByRecipeIdAndUserId(recipeId, userId).map(Rating::getStars).orElse(0);
    }

    // ========== Comments ==========
    public Comment addComment(int recipeId, int userId, String content) {
        Comment c = new Comment();
        c.setRecipeId(recipeId);
        c.setUserId(userId);
        c.setContent(content);
        return commentRepo.save(c);
    }

    public List<Comment> getComments(int recipeId) {
        List<Comment> comments = commentRepo.findByRecipeIdOrderByCreatedAtDesc(recipeId);
        comments.forEach(c -> userRepo.findById(c.getUserId()).ifPresent(u -> c.setUserName(u.getDisplayName())));
        return comments;
    }

    public void deleteComment(int commentId) { commentRepo.deleteById(commentId); }

    // ========== Favorites ==========
    @Transactional
    public boolean toggleFavorite(int recipeId, int userId) {
        Optional<Favorite> existing = favoriteRepo.findByRecipeIdAndUserId(recipeId, userId);
        if (existing.isPresent()) {
            favoriteRepo.delete(existing.get());
            return false; // removed
        } else {
            Favorite f = new Favorite();
            f.setRecipeId(recipeId);
            f.setUserId(userId);
            favoriteRepo.save(f);
            return true; // added
        }
    }

    public boolean isFavorite(int recipeId, int userId) {
        return favoriteRepo.existsByRecipeIdAndUserId(recipeId, userId);
    }

    public List<Recipe> getFavorites(int userId) {
        return favoriteRepo.findByUserId(userId).stream()
                .map(f -> getRecipeDetail(f.getRecipeId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // ========== View History ==========
    public void addView(int recipeId, int userId) {
        ViewHistory v = new ViewHistory();
        v.setRecipeId(recipeId);
        v.setUserId(userId);
        viewHistoryRepo.save(v);
    }

    public List<Recipe> getViewHistory(int userId) {
        return viewHistoryRepo.findRecentRecipeIds(userId).stream()
                .limit(20)
                .map(this::getRecipeDetail)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // ========== Categories ==========
    public List<Category> getCategories() { return categoryRepo.findAll(); }

    // ========== Stats ==========
    public long getTotalRecipes() { return recipeRepo.count(); }
    public long getTotalViews() { return viewHistoryRepo.count(); }

    // ========== Helpers ==========
    private void enrichRecipe(Recipe r) {
        categoryRepo.findById(r.getCategoryId() != null ? r.getCategoryId() : 0).ifPresent(c -> r.setCategoryName(c.getName()));
        userRepo.findById(r.getUserId()).ifPresent(u -> r.setAuthorName(u.getDisplayName()));
        try { r.setAvgRating(ratingRepo.getAvgRating(r.getId())); } catch (Exception e) { r.setAvgRating(0); }
        r.setRatingCount((int) ratingRepo.countByRecipeId(r.getId()));
        r.setIngredients(ingredientRepo.findByRecipeIdOrderById(r.getId()));
        r.setSteps(stepRepo.findByRecipeIdOrderByStepNumber(r.getId()));
    }
}
