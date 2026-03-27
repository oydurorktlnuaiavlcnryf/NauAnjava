package dao;

import database.DatabaseConfig;
import model.Recipe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public void toggle(int recipeId, int userId) throws SQLException {
        if (isFavorite(recipeId, userId)) {
            remove(recipeId, userId);
        } else {
            add(recipeId, userId);
        }
    }

    public boolean isFavorite(int recipeId, int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM favorites WHERE recipe_id=? AND user_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    private void add(int recipeId, int userId) throws SQLException {
        String sql = "INSERT IGNORE INTO favorites (recipe_id, user_id) VALUES (?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void remove(int recipeId, int userId) throws SQLException {
        String sql = "DELETE FROM favorites WHERE recipe_id=? AND user_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public List<Integer> getFavoriteRecipeIds(int userId) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT recipe_id FROM favorites WHERE user_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("recipe_id"));
            }
        }
        return ids;
    }
}
