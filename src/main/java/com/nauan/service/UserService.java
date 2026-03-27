package com.nauan.service;

import com.nauan.model.User;
import com.nauan.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired private UserRepository userRepo;
    @Autowired private BCryptPasswordEncoder encoder;

    public User register(String email, String password, String displayName) throws Exception {
        if (email == null || email.isBlank()) throw new Exception("Email không được để trống!");
        if (password == null || password.length() < 6) throw new Exception("Mật khẩu phải có ít nhất 6 ký tự!");
        if (displayName == null || displayName.isBlank()) throw new Exception("Tên hiển thị không được để trống!");
        if (userRepo.existsByEmail(email)) throw new Exception("Email đã được sử dụng!");

        User user = new User(email, encoder.encode(password), displayName);
        return userRepo.save(user);
    }

    public User login(String email, String password) throws Exception {
        if (email == null || email.isBlank()) throw new Exception("Email không được để trống!");
        User user = userRepo.findByEmail(email).orElseThrow(() -> new Exception("Email không tồn tại!"));
        if (user.isLocked()) throw new Exception("Tài khoản đã bị khóa!");
        if (!encoder.matches(password, user.getPasswordHash())) throw new Exception("Mật khẩu không đúng!");
        return user;
    }

    public void changePassword(int userId, String oldPassword, String newPassword) throws Exception {
        if (newPassword == null || newPassword.length() < 6) throw new Exception("Mật khẩu mới phải có ít nhất 6 ký tự!");
        User user = userRepo.findById(userId).orElseThrow(() -> new Exception("User không tồn tại!"));
        if (!encoder.matches(oldPassword, user.getPasswordHash())) throw new Exception("Mật khẩu cũ không đúng!");
        user.setPasswordHash(encoder.encode(newPassword));
        userRepo.save(user);
    }

    public void resetPassword(String email) throws Exception {
        User user = userRepo.findByEmail(email).orElseThrow(() -> new Exception("Email không tồn tại!"));
        user.setPasswordHash(encoder.encode("123456"));
        userRepo.save(user);
    }

    public User getUser(int id) { return userRepo.findById(id).orElse(null); }
    public List<User> getAllUsers() { return userRepo.findAll(); }
    public User updateProfile(User user) { return userRepo.save(user); }

    public void toggleLock(int userId) {
        userRepo.findById(userId).ifPresent(u -> { u.setLocked(!u.isLocked()); userRepo.save(u); });
    }

    public void changeRole(int userId, String role) {
        userRepo.findById(userId).ifPresent(u -> { u.setRole(role); userRepo.save(u); });
    }

    public void deleteUser(int userId) { userRepo.deleteById(userId); }
    public long getTotalUsers() { return userRepo.count(); }
}
