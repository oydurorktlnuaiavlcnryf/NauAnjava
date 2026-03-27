package dao;

import database.DatabaseConfig;
import model.Comment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO {
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    public Comment create(Comment comment) throws SQLException {
        String sql = "INSERT INTO comments (recipe_id, user_id, content) VALUES (?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, comment.getRecipeId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) comment.setId(rs.getInt(1));
            }
        }
        return comment;
    }

    public List<Comment> findByRecipeId(int recipeId) throws SQLException {
        List<Comment> list = new ArrayList<>();
        String sql = "SELECT c.*, u.display_name as user_name FROM comments c JOIN users u ON c.user_id = u.id WHERE c.recipe_id=? ORDER BY c.created_at DESC";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comment cm = new Comment();
                    cm.setId(rs.getInt("id"));
                    cm.setRecipeId(rs.getInt("recipe_id"));
                    cm.setUserId(rs.getInt("user_id"));
                    cm.setContent(rs.getString("content"));
                    cm.setCreatedAt(rs.getTimestamp("created_at"));
                    cm.setUserName(rs.getString("user_name"));
                    list.add(cm);
                }
            }
        }
        return list;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM comments WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
