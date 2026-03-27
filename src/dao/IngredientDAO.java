package dao;

import database.DatabaseConfig;
import model.Ingredient;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public void createAll(int recipeId, List<Ingredient> ingredients) throws SQLException {
        String sql = "INSERT INTO ingredients (recipe_id, name, quantity, unit) VALUES (?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Ingredient ing : ingredients) {
                ps.setInt(1, recipeId);
                ps.setString(2, ing.getName());
                ps.setString(3, ing.getQuantity());
                ps.setString(4, ing.getUnit());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<Ingredient> findByRecipeId(int recipeId) throws SQLException {
        List<Ingredient> list = new ArrayList<>();
        String sql = "SELECT * FROM ingredients WHERE recipe_id = ? ORDER BY id";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ingredient i = new Ingredient();
                    i.setId(rs.getInt("id"));
                    i.setRecipeId(rs.getInt("recipe_id"));
                    i.setName(rs.getString("name"));
                    i.setQuantity(rs.getString("quantity"));
                    i.setUnit(rs.getString("unit"));
                    list.add(i);
                }
            }
        }
        return list;
    }

    public void deleteByRecipeId(int recipeId) throws SQLException {
        String sql = "DELETE FROM ingredients WHERE recipe_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.executeUpdate();
        }
    }
}
