package com.photogram.dao;

import com.photogram.model.User;
import com.photogram.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {

    public boolean existsByUsernameOrEmail(String username, String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public User create(String username, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash, display_name) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return findById(rs.getInt("id")).orElseThrow();
                }
            }
        }
        throw new SQLException("Не удалось создать пользователя");
    }

    public Optional<User> findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? OR email = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapUser(rs);
                    loadStats(user);
                    return Optional.of(user);
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapUser(rs);
                    loadStats(user);
                    return Optional.of(user);
                }
            }
        }
        return Optional.empty();
    }

    public void updateProfile(int userId, String displayName, String bio, String avatarPath) throws SQLException {
        String sql = "UPDATE users SET display_name = ?, bio = ?, avatar_path = COALESCE(?, avatar_path) WHERE id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, displayName);
            ps.setString(2, bio);
            ps.setString(3, avatarPath);
            ps.setInt(4, userId);
            ps.executeUpdate();
        }
    }

    public List<User> search(String query, int limit) throws SQLException {
        String sql = """
            SELECT u.* FROM users u
            WHERE u.username ILIKE ? OR u.display_name ILIKE ? OR u.email ILIKE ?
            ORDER BY u.username LIMIT ?
            """;
        String pattern = "%" + query + "%";
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setInt(4, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = mapUser(rs);
                    loadStats(u);
                    list.add(u);
                }
            }
        }
        return list;
    }

    public List<User> findFollowers(int userId) throws SQLException {
        return findRelated(userId, "follower_id", "following_id");
    }

    public List<User> findFollowing(int userId) throws SQLException {
        return findRelated(userId, "following_id", "follower_id");
    }

    private List<User> findRelated(int userId, String joinCol, String filterCol) throws SQLException {
        String sql = "SELECT u.* FROM follows f JOIN users u ON u.id = f." + joinCol
                + " WHERE f." + filterCol + " = ? ORDER BY u.username";
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUser(rs));
                }
            }
        }
        return list;
    }

    private void loadStats(User user) throws SQLException {
        try (Connection c = DatabaseUtil.getConnection()) {
            user.setPostsCount(count(c, "SELECT COUNT(*) FROM posts WHERE user_id = ?", user.getId()));
            user.setFollowersCount(count(c, "SELECT COUNT(*) FROM follows WHERE following_id = ?", user.getId()));
            user.setFollowingCount(count(c, "SELECT COUNT(*) FROM follows WHERE follower_id = ?", user.getId()));
        }
    }

    private int count(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setDisplayName(rs.getString("display_name"));
        u.setBio(rs.getString("bio"));
        u.setAvatarPath(rs.getString("avatar_path"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            u.setCreatedAt(ts.toLocalDateTime());
        }
        return u;
    }
}
