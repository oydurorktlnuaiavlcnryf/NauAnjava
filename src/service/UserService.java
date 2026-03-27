package service;

import dao.UserDAO;
import model.User;
import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    public User getUser(int id) throws SQLException {
        return userDAO.findById(id);
    }

    public void updateProfile(User user) throws SQLException {
        userDAO.update(user);
        // Update session if current user
        if (AuthService.getCurrentUser() != null && AuthService.getCurrentUser().getId() == user.getId()) {
            AuthService.setCurrentUser(user);
        }
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    public void toggleLock(int userId) throws SQLException {
        User user = userDAO.findById(userId);
        if (user != null) {
            user.setLocked(!user.isLocked());
            userDAO.update(user);
        }
    }

    public void changeRole(int userId, String newRole) throws SQLException {
        User user = userDAO.findById(userId);
        if (user != null) {
            user.setRole(newRole);
            userDAO.update(user);
        }
    }

    public void deleteUser(int userId) throws SQLException {
        userDAO.delete(userId);
    }

    public int getTotalUsers() throws SQLException {
        return userDAO.countAll();
    }
}
