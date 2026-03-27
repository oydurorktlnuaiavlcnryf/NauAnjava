package dao;

import database.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ViewHistoryDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public void addView(int recipeId, int userId) throws SQLException {
        String sql = "INSERT INTO view_history (recipe_id, user_id) VALUES (?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public List<Integer> getRecentViewedRecipeIds(int userId, int limit) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT DISTINCT recipe_id FROM view_history WHERE user_id=? ORDER BY viewed_at DESC LIMIT ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("recipe_id"));
            }
        }
        return ids;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM view_history";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
