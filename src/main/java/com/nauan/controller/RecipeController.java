package com.nauan.controller;

import com.nauan.model.*;
import com.nauan.service.RecipeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
    @Autowired private RecipeService recipeService;

    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));

        if (file.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "File trống"));

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Chỉ chấp nhận file hình ảnh"));
        }

        try {
            // Create uploads directory if not exists
            Path uploadDir = Paths.get("uploads").toAbsolutePath();
            Files.createDirectories(uploadDir);

            // Generate unique filename
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + ext;

            // Save file
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String imageUrl = "/uploads/" + filename;
            return ResponseEntity.ok(Map.of("imagePath", imageUrl));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Lỗi lưu file: " + e.getMessage()));
        }
    }

    @GetMapping
    public List<Recipe> getAll(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Integer categoryId,
                               @RequestParam(required = false) String difficulty) {
        return recipeService.search(keyword, categoryId, difficulty);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDetail(@PathVariable int id, HttpSession session) {
        Recipe recipe = recipeService.getRecipeDetail(id);
        if (recipe == null) return ResponseEntity.notFound().build();
        User user = (User) session.getAttribute("user");
        if (user != null) recipeService.addView(id, user.getId());
        return ResponseEntity.ok(recipe);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));

        Recipe recipe = new Recipe();
        recipe.setTitle((String) body.get("title"));
        recipe.setDescription((String) body.getOrDefault("description", ""));
        recipe.setImagePath((String) body.getOrDefault("imagePath", ""));
        recipe.setCookTimeMinutes(body.get("cookTimeMinutes") != null ? ((Number) body.get("cookTimeMinutes")).intValue() : 30);
        recipe.setDifficulty((String) body.getOrDefault("difficulty", "MEDIUM"));
        recipe.setCategoryId(body.get("categoryId") != null ? ((Number) body.get("categoryId")).intValue() : null);
        recipe.setUserId(user.getId());
        recipe.setStatus("APPROVED");

        List<Ingredient> ingredients = parseIngredients(body);
        List<RecipeStep> steps = parseSteps(body);

        Recipe saved = recipeService.createRecipe(recipe, ingredients, steps);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));

        Recipe recipe = recipeService.getRecipeDetail(id);
        if (recipe == null) return ResponseEntity.notFound().build();
        if (recipe.getUserId() != user.getId() && !"ADMIN".equals(user.getRole()))
            return ResponseEntity.status(403).body(Map.of("error", "Không có quyền sửa!"));

        recipe.setTitle((String) body.getOrDefault("title", recipe.getTitle()));
        recipe.setDescription((String) body.getOrDefault("description", recipe.getDescription()));
        recipe.setImagePath((String) body.getOrDefault("imagePath", recipe.getImagePath()));
        recipe.setCookTimeMinutes(body.get("cookTimeMinutes") != null ? ((Number) body.get("cookTimeMinutes")).intValue() : recipe.getCookTimeMinutes());
        recipe.setDifficulty((String) body.getOrDefault("difficulty", recipe.getDifficulty()));
        recipe.setCategoryId(body.get("categoryId") != null ? ((Number) body.get("categoryId")).intValue() : recipe.getCategoryId());

        recipeService.updateRecipe(recipe, parseIngredients(body), parseSteps(body));
        return ResponseEntity.ok(Map.of("message", "Cập nhật thành công"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        Recipe recipe = recipeService.getRecipeDetail(id);
        if (recipe == null) return ResponseEntity.notFound().build();
        if (recipe.getUserId() != user.getId() && !"ADMIN".equals(user.getRole()))
            return ResponseEntity.status(403).body(Map.of("error", "Không có quyền xóa!"));
        recipeService.deleteRecipe(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa"));
    }

    @GetMapping("/my")
    public ResponseEntity<?> myRecipes(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        return ResponseEntity.ok(recipeService.getMyRecipes(user.getId()));
    }

    @GetMapping("/suggestions")
    public ResponseEntity<?> suggestions(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        return ResponseEntity.ok(recipeService.getSuggestions(user.getId()));
    }

    @GetMapping("/favorites")
    public ResponseEntity<?> favorites(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        return ResponseEntity.ok(recipeService.getFavorites(user.getId()));
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<?> toggleFavorite(@PathVariable int id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        boolean added = recipeService.toggleFavorite(id, user.getId());
        return ResponseEntity.ok(Map.of("isFavorite", added));
    }

    @GetMapping("/{id}/is-favorite")
    public ResponseEntity<?> isFavorite(@PathVariable int id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.ok(Map.of("isFavorite", false));
        return ResponseEntity.ok(Map.of("isFavorite", recipeService.isFavorite(id, user.getId())));
    }

    @PostMapping("/{id}/rate")
    public ResponseEntity<?> rate(@PathVariable int id, @RequestBody Map<String, Integer> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        recipeService.rateRecipe(id, user.getId(), body.get("stars"));
        return ResponseEntity.ok(Map.of("message", "Đã đánh giá"));
    }

    @GetMapping("/{id}/my-rating")
    public ResponseEntity<?> myRating(@PathVariable int id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.ok(Map.of("stars", 0));
        return ResponseEntity.ok(Map.of("stars", recipeService.getUserRating(id, user.getId())));
    }

    @GetMapping("/{id}/comments")
    public List<Comment> getComments(@PathVariable int id) {
        return recipeService.getComments(id);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable int id, @RequestBody Map<String, String> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        Comment c = recipeService.addComment(id, user.getId(), body.get("content"));
        c.setUserName(user.getDisplayName());
        return ResponseEntity.ok(c);
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable int commentId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        recipeService.deleteComment(commentId);
        return ResponseEntity.ok(Map.of("message", "Đã xóa bình luận"));
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        return ResponseEntity.ok(recipeService.getViewHistory(user.getId()));
    }

    @GetMapping("/search-by-ingredients")
    public ResponseEntity<?> searchByIngredients(@RequestParam String ingredients, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        List<String> ingredientList = Arrays.asList(ingredients.split(","));
        return ResponseEntity.ok(recipeService.searchByIngredients(ingredientList));
    }

    @GetMapping("/categories")
    public List<Category> categories() { return recipeService.getCategories(); }

    // ========== Helpers ==========
    @SuppressWarnings("unchecked")
    private List<Ingredient> parseIngredients(Map<String, Object> body) {
        List<Ingredient> list = new ArrayList<>();
        Object raw = body.get("ingredients");
        if (raw instanceof List) {
            for (Object item : (List<?>) raw) {
                Map<String, Object> m = (Map<String, Object>) item;
                Ingredient i = new Ingredient();
                i.setName(String.valueOf(m.getOrDefault("name", "")));
                i.setQuantity(String.valueOf(m.getOrDefault("quantity", "")));
                i.setUnit(String.valueOf(m.getOrDefault("unit", "")));
                try { i.setCalories(m.get("calories") != null ? ((Number) m.get("calories")).doubleValue() : 0); } catch (Exception e) {}
                try { i.setProtein(m.get("protein") != null ? ((Number) m.get("protein")).doubleValue() : 0); } catch (Exception e) {}
                try { i.setCarbs(m.get("carbs") != null ? ((Number) m.get("carbs")).doubleValue() : 0); } catch (Exception e) {}
                try { i.setFat(m.get("fat") != null ? ((Number) m.get("fat")).doubleValue() : 0); } catch (Exception e) {}
                if (!i.getName().isBlank()) list.add(i);
            }
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private List<RecipeStep> parseSteps(Map<String, Object> body) {
        List<RecipeStep> list = new ArrayList<>();
        Object raw = body.get("steps");
        if (raw instanceof List) {
            int num = 1;
            for (Object item : (List<?>) raw) {
                Map<String, Object> m = (Map<String, Object>) item;
                RecipeStep s = new RecipeStep();
                s.setStepNumber(num++);
                s.setDescription((String) m.getOrDefault("description", ""));
                try { s.setDurationMinutes(m.get("durationMinutes") != null ? ((Number) m.get("durationMinutes")).intValue() : 0); } catch (Exception e) {}
                if (!s.getDescription().isBlank()) list.add(s);
            }
        }
        return list;
    }
}
