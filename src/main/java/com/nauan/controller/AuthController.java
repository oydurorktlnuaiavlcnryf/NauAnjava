package com.nauan.controller;

import com.nauan.model.User;
import com.nauan.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body, HttpSession session) {
        try {
            User user = userService.register(body.get("email"), body.get("password"), body.get("displayName"));
            session.setAttribute("user", user);
            return ResponseEntity.ok(toMap(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        try {
            User user = userService.login(body.get("email"), body.get("password"));
            session.setAttribute("user", user);
            return ResponseEntity.ok(toMap(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Đã đăng xuất"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        // Refresh user data
        user = userService.getUser(user.getId());
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "User không tồn tại"));
        session.setAttribute("user", user);
        return ResponseEntity.ok(toMap(user));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        try {
            userService.changePassword(user.getId(), body.get("oldPassword"), body.get("newPassword"));
            return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        try {
            userService.resetPassword(body.get("email"));
            return ResponseEntity.ok(Map.of("message", "Mật khẩu đã reset thành: 123456"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        user = userService.getUser(user.getId());
        user.setDisplayName(body.getOrDefault("displayName", user.getDisplayName()));
        user.setBio(body.getOrDefault("bio", user.getBio()));
        user = userService.updateProfile(user);
        session.setAttribute("user", user);
        return ResponseEntity.ok(toMap(user));
    }

    @DeleteMapping("/account")
    public ResponseEntity<?> deleteAccount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        userService.deleteUser(user.getId());
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Đã xóa tài khoản"));
    }

    private Map<String, Object> toMap(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("email", u.getEmail());
        m.put("displayName", u.getDisplayName());
        m.put("bio", u.getBio());
        m.put("role", u.getRole());
        m.put("avatarPath", u.getAvatarPath());
        m.put("isLocked", u.isLocked());
        m.put("createdAt", u.getCreatedAt());
        return m;
    }
}
