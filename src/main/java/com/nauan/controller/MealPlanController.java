package com.nauan.controller;

import com.nauan.model.*;
import com.nauan.service.RecipeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.*;

@RestController
@RequestMapping("/api/meal-plan")
public class MealPlanController {
    @Autowired private RecipeService recipeService;

    @GetMapping
    public ResponseEntity<?> getMealPlans(
            @RequestParam String startDate, @RequestParam String endDate, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        return ResponseEntity.ok(recipeService.getMealPlans(user.getId(), Date.valueOf(startDate), Date.valueOf(endDate)));
    }

    @PostMapping
    public ResponseEntity<?> addMealPlan(@RequestBody Map<String, Object> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));

        Date planDate = Date.valueOf((String) body.get("planDate"));
        String mealType = (String) body.get("mealType");
        int recipeId = ((Number) body.get("recipeId")).intValue();

        MealPlan mp = recipeService.addMealPlan(user.getId(), planDate, mealType, recipeId);
        return ResponseEntity.ok(mp);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMealPlan(@PathVariable int id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        recipeService.deleteMealPlan(id, user.getId());
        return ResponseEntity.ok(Map.of("message", "Đã xóa"));
    }

    @GetMapping("/shopping-list")
    public ResponseEntity<?> getShoppingList(
            @RequestParam String startDate, @RequestParam String endDate, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        return ResponseEntity.ok(recipeService.getShoppingList(user.getId(), Date.valueOf(startDate), Date.valueOf(endDate)));
    }
}
