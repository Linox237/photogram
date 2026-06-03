package com.photogram.dao;

import com.photogram.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LikeDao {

    public boolean toggle(int userId, int postId) throws SQLException {
        if (isLiked(userId, postId, null)) {
            unlike(userId, postId);
            return false;
        }
        like(userId, postId);
        return true;
    }

    public void like(int userId, int postId) throws SQLException {
        String sql = "INSERT INTO likes (user_id, post_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, postId);
            ps.executeUpdate();
        }
    }

    public void unlike(int userId, int postId) throws SQLException {
        String sql = "DELETE FROM likes WHERE user_id = ? AND post_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, postId);
            ps.executeUpdate();
        }
    }

    public boolean isLiked(int userId, int postId, Connection existing) throws SQLException {
        String sql = "SELECT 1 FROM likes WHERE user_id = ? AND post_id = ?";
        if (existing != null) {
            try (PreparedStatement ps = existing.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, postId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, postId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int count(int postId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM likes WHERE post_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
