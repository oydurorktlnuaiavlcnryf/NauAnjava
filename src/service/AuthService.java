package service;

import dao.UserDAO;
import model.User;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private static User currentUser;

    public User register(String email, String password, String displayName) throws Exception {
        if (email == null || email.isBlank()) throw new Exception("Email không được để trống!");
        if (password == null || password.length() < 6) throw new Exception("Mật khẩu phải có ít nhất 6 ký tự!");
        if (displayName == null || displayName.isBlank()) throw new Exception("Tên hiển thị không được để trống!");

        if (userDAO.findByEmail(email) != null) {
            throw new Exception("Email đã được sử dụng!");
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(email, hash, displayName);
        return userDAO.create(user);
    }

    public User login(String email, String password) throws Exception {
        if (email == null || email.isBlank()) throw new Exception("Email không được để trống!");
        if (password == null || password.isBlank()) throw new Exception("Mật khẩu không được để trống!");

        User user = userDAO.findByEmail(email);
        if (user == null) throw new Exception("Email không tồn tại!");
        if (user.isLocked()) throw new Exception("Tài khoản đã bị khóa!");
        if (!BCrypt.checkpw(password, user.getPasswordHash())) throw new Exception("Mật khẩu không đúng!");

        currentUser = user;
        return user;
    }

    public void changePassword(int userId, String oldPassword, String newPassword) throws Exception {
        if (newPassword == null || newPassword.length() < 6) throw new Exception("Mật khẩu mới phải có ít nhất 6 ký tự!");

        User user = userDAO.findById(userId);
        if (user == null) throw new Exception("Người dùng không tồn tại!");
        if (!BCrypt.checkpw(oldPassword, user.getPasswordHash())) throw new Exception("Mật khẩu cũ không đúng!");

        String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userDAO.updatePassword(userId, hash);
    }

    public void resetPassword(String email) throws Exception {
        User user = userDAO.findByEmail(email);
        if (user == null) throw new Exception("Email không tồn tại!");
        // Reset to default password "123456"
        String hash = BCrypt.hashpw("123456", BCrypt.gensalt());
        userDAO.updatePassword(user.getId(), hash);
    }

    public static User getCurrentUser() { return currentUser; }
    public static void setCurrentUser(User user) { currentUser = user; }
    public static void logout() { currentUser = null; }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }

    public static boolean isManager() {
        return currentUser != null && ("MANAGER".equals(currentUser.getRole()) || "ADMIN".equals(currentUser.getRole()));
    }
}
