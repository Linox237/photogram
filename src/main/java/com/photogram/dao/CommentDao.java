package com.photogram.dao;

import com.photogram.model.Comment;
import com.photogram.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CommentDao {

    public Comment add(int postId, int userId, String text) throws SQLException {
        String sql = "INSERT INTO comments (post_id, user_id, text) VALUES (?, ?, ?) RETURNING id";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            ps.setString(3, text);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return findById(rs.getInt("id")).orElseThrow();
                }
            }
        }
        throw new SQLException("Не удалось добавить комментарий");
    }

    public Optional<Comment> findById(int id) throws SQLException {
        String sql = """
            SELECT c.*, u.username AS author_username, u.display_name AS author_display_name
            FROM comments c JOIN users u ON u.id = c.user_id WHERE c.id = ?
            """;
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Comment> findByPostId(int postId) throws SQLException {
        String sql = """
            SELECT c.*, u.username AS author_username, u.display_name AS author_display_name
            FROM comments c JOIN users u ON u.id = c.user_id
            WHERE c.post_id = ? ORDER BY c.created_at ASC
            """;
        List<Comment> list = new ArrayList<>();
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public void update(int commentId, int userId, String text) throws SQLException {
        String sql = "UPDATE comments SET text = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND user_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, text);
            ps.setInt(2, commentId);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    public boolean delete(int commentId, int userId) throws SQLException {
        String sql = "DELETE FROM comments WHERE id = ? AND user_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private Comment map(ResultSet rs) throws SQLException {
        Comment c = new Comment();
        c.setId(rs.getInt("id"));
        c.setPostId(rs.getInt("post_id"));
        c.setUserId(rs.getInt("user_id"));
        c.setText(rs.getString("text"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            c.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            c.setUpdatedAt(updated.toLocalDateTime());
        }
        c.setAuthorUsername(rs.getString("author_username"));
        c.setAuthorDisplayName(rs.getString("author_display_name"));
        return c;
    }
}
