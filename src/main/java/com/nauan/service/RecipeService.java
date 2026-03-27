package com.nauan.service;

import com.nauan.model.*;
import com.nauan.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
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
    @Autowired private MealPlanRepository mealPlanRepo;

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

    // ========== Search by Ingredients (Tủ lạnh có gì?) ==========
    public List<Recipe> searchByIngredients(List<String> ingredientNames) {
        List<Recipe> allRecipes = recipeRepo.findByStatusOrderByCreatedAtDesc("APPROVED");
        List<Recipe> results = new ArrayList<>();

        for (Recipe recipe : allRecipes) {
            enrichRecipe(recipe);
            List<Ingredient> recipeIngredients = recipe.getIngredients();
            if (recipeIngredients.isEmpty()) continue;

            int matchCount = 0;
            for (Ingredient ri : recipeIngredients) {
                String riName = ri.getName().toLowerCase();
                for (String userIng : ingredientNames) {
                    if (riName.contains(userIng.toLowerCase().trim()) || userIng.toLowerCase().trim().contains(riName)) {
                        matchCount++;
                        break;
                    }
                }
            }

            if (matchCount > 0) {
                int percent = (int) Math.round((double) matchCount / recipeIngredients.size() * 100);
                recipe.setMatchPercent(percent);
                results.add(recipe);
            }
        }

        results.sort((a, b) -> b.getMatchPercent() - a.getMatchPercent());
        return results;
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
            return false;
        } else {
            Favorite f = new Favorite();
            f.setRecipeId(recipeId);
            f.setUserId(userId);
            favoriteRepo.save(f);
            return true;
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

    // ========== Meal Plan ==========
    public MealPlan addMealPlan(int userId, Date planDate, String mealType, int recipeId) {
        MealPlan mp = new MealPlan();
        mp.setUserId(userId);
        mp.setPlanDate(planDate);
        mp.setMealType(mealType);
        mp.setRecipeId(recipeId);
        return mealPlanRepo.save(mp);
    }

    public List<MealPlan> getMealPlans(int userId, Date startDate, Date endDate) {
        List<MealPlan> plans = mealPlanRepo.findByUserIdAndPlanDateBetweenOrderByPlanDateAscMealTypeAsc(userId, startDate, endDate);
        plans.forEach(p -> {
            recipeRepo.findById(p.getRecipeId()).ifPresent(r -> {
                p.setRecipeTitle(r.getTitle());
                p.setRecipeImage(r.getImagePath());
                p.setCookTimeMinutes(r.getCookTimeMinutes());
            });
        });
        return plans;
    }

    @Transactional
    public void deleteMealPlan(int planId, int userId) {
        mealPlanRepo.deleteByIdAndUserId(planId, userId);
    }

    public List<Map<String, Object>> getShoppingList(int userId, Date startDate, Date endDate) {
        List<MealPlan> plans = mealPlanRepo.findByUserIdAndPlanDateBetweenOrderByPlanDateAscMealTypeAsc(userId, startDate, endDate);
        Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();

        for (MealPlan plan : plans) {
            List<Ingredient> ingredients = ingredientRepo.findByRecipeIdOrderById(plan.getRecipeId());
            for (Ingredient ing : ingredients) {
                String key = ing.getName().toLowerCase().trim();
                if (grouped.containsKey(key)) {
                    Map<String, Object> item = grouped.get(key);
                    try {
                        double existing = Double.parseDouble(item.get("quantity").toString());
                        double add = Double.parseDouble(ing.getQuantity());
                        item.put("quantity", String.valueOf(existing + add));
                    } catch (NumberFormatException e) {
                        // Non-numeric quantity, just keep original
                    }
                } else {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", ing.getName());
                    item.put("quantity", ing.getQuantity());
                    item.put("unit", ing.getUnit());
                    grouped.put(key, item);
                }
            }
        }
        return new ArrayList<>(grouped.values());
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
        List<Ingredient> ingredients = ingredientRepo.findByRecipeIdOrderById(r.getId());
        r.setIngredients(ingredients);
        r.setSteps(stepRepo.findByRecipeIdOrderByStepNumber(r.getId()));

        // Calculate nutrition
        double cal = 0, pro = 0, carb = 0, fat = 0;
        for (Ingredient ing : ingredients) {
            cal += ing.getCalories();
            pro += ing.getProtein();
            carb += ing.getCarbs();
            fat += ing.getFat();
        }
        r.setTotalCalories(Math.round(cal * 10.0) / 10.0);
        r.setTotalProtein(Math.round(pro * 10.0) / 10.0);
        r.setTotalCarbs(Math.round(carb * 10.0) / 10.0);
        r.setTotalFat(Math.round(fat * 10.0) / 10.0);
    }
}
