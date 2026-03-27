package dao;

import database.DatabaseConfig;
import model.Rating;
import java.sql.*;

public class RatingDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public void upsert(Rating rating) throws SQLException {
        String sql = "INSERT INTO ratings (recipe_id, user_id, stars) VALUES (?,?,?) ON DUPLICATE KEY UPDATE stars=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rating.getRecipeId());
            ps.setInt(2, rating.getUserId());
            ps.setInt(3, rating.getStars());
            ps.setInt(4, rating.getStars());
            ps.executeUpdate();
        }
    }

    public int getUserRating(int recipeId, int userId) throws SQLException {
        String sql = "SELECT stars FROM ratings WHERE recipe_id=? AND user_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("stars");
            }
        }
        return 0;
    }

    public double getAvgRating(int recipeId) throws SQLException {
        String sql = "SELECT COALESCE(AVG(stars), 0) FROM ratings WHERE recipe_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0;
    }
}
