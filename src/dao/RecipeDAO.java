package dao;

import database.DatabaseConfig;
import model.Recipe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public Recipe create(Recipe recipe) throws SQLException {
        String sql = "INSERT INTO recipes (title, description, image_path, cook_time_minutes, difficulty, category_id, user_id, status) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, recipe.getTitle());
            ps.setString(2, recipe.getDescription());
            ps.setString(3, recipe.getImagePath() != null ? recipe.getImagePath() : "");
            ps.setInt(4, recipe.getCookTimeMinutes());
            ps.setString(5, recipe.getDifficulty());
            if (recipe.getCategoryId() > 0) ps.setInt(6, recipe.getCategoryId());
            else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, recipe.getUserId());
            ps.setString(8, recipe.getStatus() != null ? recipe.getStatus() : "APPROVED");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) recipe.setId(rs.getInt(1));
            }
        }
        return recipe;
    }

    public Recipe findById(int id) throws SQLException {
        String sql = """
            SELECT r.*, c.name as category_name, u.display_name as author_name,
                   COALESCE(AVG(rt.stars), 0) as avg_rating, COUNT(rt.id) as rating_count
            FROM recipes r
            LEFT JOIN categories c ON r.category_id = c.id
            LEFT JOIN users u ON r.user_id = u.id
            LEFT JOIN ratings rt ON r.id = rt.recipe_id
            WHERE r.id = ?
            GROUP BY r.id
        """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Recipe> findAll() throws SQLException {
        return findWithFilter(null, null, null, null, null);
    }

    public List<Recipe> findByUserId(int userId) throws SQLException {
        String sql = """
            SELECT r.*, c.name as category_name, u.display_name as author_name,
                   COALESCE(AVG(rt.stars), 0) as avg_rating, COUNT(rt.id) as rating_count
            FROM recipes r
            LEFT JOIN categories c ON r.category_id = c.id
            LEFT JOIN users u ON r.user_id = u.id
            LEFT JOIN ratings rt ON r.id = rt.recipe_id
            WHERE r.user_id = ?
            GROUP BY r.id ORDER BY r.created_at DESC
        """;
        List<Recipe> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Recipe> findWithFilter(String keyword, Integer categoryId, String difficulty, Integer maxTime, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("""
            SELECT r.*, c.name as category_name, u.display_name as author_name,
                   COALESCE(AVG(rt.stars), 0) as avg_rating, COUNT(rt.id) as rating_count
            FROM recipes r
            LEFT JOIN categories c ON r.category_id = c.id
            LEFT JOIN users u ON r.user_id = u.id
            LEFT JOIN ratings rt ON r.id = rt.recipe_id
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (r.title LIKE ? OR r.description LIKE ? OR EXISTS (SELECT 1 FROM ingredients i WHERE i.recipe_id = r.id AND i.name LIKE ?))");
            String kw = "%" + keyword + "%";
            params.add(kw); params.add(kw); params.add(kw);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND r.category_id = ?");
            params.add(categoryId);
        }
        if (difficulty != null && !difficulty.isBlank()) {
            sql.append(" AND r.difficulty = ?");
            params.add(difficulty);
        }
        if (maxTime != null && maxTime > 0) {
            sql.append(" AND r.cook_time_minutes <= ?");
            params.add(maxTime);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND r.status = ?");
            params.add(status);
        } else {
            sql.append(" AND r.status = 'APPROVED'");
        }

        sql.append(" GROUP BY r.id ORDER BY r.created_at DESC");

        List<Recipe> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof String) ps.setString(i + 1, (String) p);
                else if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void update(Recipe recipe) throws SQLException {
        String sql = "UPDATE recipes SET title=?, description=?, image_path=?, cook_time_minutes=?, difficulty=?, category_id=?, status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recipe.getTitle());
            ps.setString(2, recipe.getDescription());
            ps.setString(3, recipe.getImagePath());
            ps.setInt(4, recipe.getCookTimeMinutes());
            ps.setString(5, recipe.getDifficulty());
            if (recipe.getCategoryId() > 0) ps.setInt(6, recipe.getCategoryId());
            else ps.setNull(6, Types.INTEGER);
            ps.setString(7, recipe.getStatus());
            ps.setInt(8, recipe.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM recipes WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM recipes";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public List<Recipe> findSuggestions(int userId, int limit) throws SQLException {
        // Suggest top-rated recipes user hasn't seen, or from favorite categories
        String sql = """
            SELECT r.*, c.name as category_name, u.display_name as author_name,
                   COALESCE(AVG(rt.stars), 0) as avg_rating, COUNT(rt.id) as rating_count
            FROM recipes r
            LEFT JOIN categories c ON r.category_id = c.id
            LEFT JOIN users u ON r.user_id = u.id
            LEFT JOIN ratings rt ON r.id = rt.recipe_id
            WHERE r.status = 'APPROVED' AND r.user_id != ?
            GROUP BY r.id
            ORDER BY avg_rating DESC, r.created_at DESC
            LIMIT ?
        """;
        List<Recipe> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Recipe mapRow(ResultSet rs) throws SQLException {
        Recipe r = new Recipe();
        r.setId(rs.getInt("id"));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setImagePath(rs.getString("image_path"));
        r.setCookTimeMinutes(rs.getInt("cook_time_minutes"));
        r.setDifficulty(rs.getString("difficulty"));
        r.setCategoryId(rs.getInt("category_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setUpdatedAt(rs.getTimestamp("updated_at"));
        try { r.setCategoryName(rs.getString("category_name")); } catch (SQLException ignored) {}
        try { r.setAuthorName(rs.getString("author_name")); } catch (SQLException ignored) {}
        try { r.setAvgRating(rs.getDouble("avg_rating")); } catch (SQLException ignored) {}
        try { r.setRatingCount(rs.getInt("rating_count")); } catch (SQLException ignored) {}
        return r;
    }
}
