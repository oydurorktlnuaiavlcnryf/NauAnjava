package com.nauan.controller;

import com.nauan.model.User;
import com.nauan.service.RecipeService;
import com.nauan.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired private UserService userService;
    @Autowired private RecipeService recipeService;

    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return user != null && ("ADMIN".equals(user.getRole()) || "MANAGER".equals(user.getRole()));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.getTotalUsers());
        stats.put("totalRecipes", recipeService.getTotalRecipes());
        stats.put("totalViews", recipeService.getTotalViews());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        return ResponseEntity.ok(userService.getAllUsers().stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId()); m.put("email", u.getEmail()); m.put("displayName", u.getDisplayName());
            m.put("role", u.getRole()); m.put("isLocked", u.isLocked()); m.put("createdAt", u.getCreatedAt());
            return m;
        }).toList());
    }

    @PutMapping("/users/{id}/toggle-lock")
    public ResponseEntity<?> toggleLock(@PathVariable int id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        userService.toggleLock(id);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật"));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> changeRole(@PathVariable int id, @RequestBody Map<String, String> body, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        userService.changeRole(id, body.get("role"));
        return ResponseEntity.ok(Map.of("message", "Đã đổi vai trò"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable int id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa"));
    }

    @GetMapping("/recipes")
    public ResponseEntity<?> getRecipes(@RequestParam(defaultValue = "APPROVED") String status, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        return ResponseEntity.ok(recipeService.getByStatus(status));
    }

    @PutMapping("/recipes/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable int id, @RequestBody Map<String, String> body, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Không có quyền"));
        var recipe = recipeService.getRecipeDetail(id);
        if (recipe == null) return ResponseEntity.notFound().build();
        recipe.setStatus(body.get("status"));
        recipeService.updateRecipe(recipe, null, null);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật trạng thái"));
    }
}
