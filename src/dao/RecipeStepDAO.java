package dao;

import database.DatabaseConfig;
import model.RecipeStep;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeStepDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public void createAll(int recipeId, List<RecipeStep> steps) throws SQLException {
        String sql = "INSERT INTO recipe_steps (recipe_id, step_number, description, image_path) VALUES (?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (RecipeStep step : steps) {
                ps.setInt(1, recipeId);
                ps.setInt(2, step.getStepNumber());
                ps.setString(3, step.getDescription());
                ps.setString(4, step.getImagePath() != null ? step.getImagePath() : "");
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<RecipeStep> findByRecipeId(int recipeId) throws SQLException {
        List<RecipeStep> list = new ArrayList<>();
        String sql = "SELECT * FROM recipe_steps WHERE recipe_id = ? ORDER BY step_number";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RecipeStep s = new RecipeStep();
                    s.setId(rs.getInt("id"));
                    s.setRecipeId(rs.getInt("recipe_id"));
                    s.setStepNumber(rs.getInt("step_number"));
                    s.setDescription(rs.getString("description"));
                    s.setImagePath(rs.getString("image_path"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public void deleteByRecipeId(int recipeId) throws SQLException {
        String sql = "DELETE FROM recipe_steps WHERE recipe_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.executeUpdate();
        }
    }
}
