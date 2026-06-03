package com.photogram.dao;

import com.photogram.model.Post;
import com.photogram.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostDao {

    private static final String POST_SELECT = """
        SELECT p.*, u.username AS author_username, u.display_name AS author_display_name,
               u.avatar_path AS author_avatar_path,
               (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.id) AS likes_count,
               (SELECT COUNT(*) FROM comments cm WHERE cm.post_id = p.id) AS comments_count
        FROM posts p JOIN users u ON u.id = p.user_id
        """;

    public Post create(int userId, String imagePath, String caption) throws SQLException {
        String sql = "INSERT INTO posts (user_id, image_path, caption) VALUES (?, ?, ?) RETURNING id";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, imagePath);
            ps.setString(3, caption);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return findById(rs.getInt("id"), userId).orElseThrow();
                }
            }
        }
        throw new SQLException("Не удалось создать публикацию");
    }

    public Optional<Post> findById(int id, Integer currentUserId) throws SQLException {
        String sql = POST_SELECT + " WHERE p.id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapPost(rs, currentUserId, c));
                }
            }
        }
        return Optional.empty();
    }

    public List<Post> findByUserId(int userId, Integer currentUserId) throws SQLException {
        String sql = POST_SELECT + " WHERE p.user_id = ? ORDER BY p.created_at DESC";
        return queryPosts(sql, ps -> ps.setInt(1, userId), currentUserId);
    }

    public List<Post> findFeed(int currentUserId, int offset, int limit) throws SQLException {
        String sql = POST_SELECT + """
            WHERE p.user_id IN (SELECT following_id FROM follows WHERE follower_id = ?)
               OR p.user_id = ?
            ORDER BY p.created_at DESC
            OFFSET ? LIMIT ?
            """;
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            ps.setInt(2, currentUserId);
            ps.setInt(3, offset);
            ps.setInt(4, limit);
            return readPosts(ps, currentUserId, c);
        }
    }

    public List<Post> search(String query, Integer currentUserId, int limit) throws SQLException {
        String sql = POST_SELECT + " WHERE p.caption ILIKE ? ORDER BY p.created_at DESC LIMIT ?";
        String pattern = "%" + query + "%";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setInt(2, limit);
            return readPosts(ps, currentUserId, c);
        }
    }

    public void updateCaption(int postId, int userId, String caption) throws SQLException {
        String sql = "UPDATE posts SET caption = ? WHERE id = ? AND user_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, caption);
            ps.setInt(2, postId);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    public boolean delete(int postId, int userId) throws SQLException {
        String sql = "DELETE FROM posts WHERE id = ? AND user_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean belongsToUser(int postId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM posts WHERE id = ? AND user_id = ?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Post> queryPosts(String sql, ThrowingConsumer<PreparedStatement> binder, Integer currentUserId) throws SQLException {
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.accept(ps);
            return readPosts(ps, currentUserId, c);
        }
    }

    private List<Post> readPosts(PreparedStatement ps, Integer currentUserId, Connection c) throws SQLException {
        List<Post> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPost(rs, currentUserId, c));
            }
        }
        return list;
    }

    private Post mapPost(ResultSet rs, Integer currentUserId, Connection c) throws SQLException {
        Post p = new Post();
        p.setId(rs.getInt("id"));
        p.setUserId(rs.getInt("user_id"));
        p.setImagePath(rs.getString("image_path"));
        p.setCaption(rs.getString("caption"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            p.setCreatedAt(ts.toLocalDateTime());
        }
        p.setAuthorUsername(rs.getString("author_username"));
        p.setAuthorDisplayName(rs.getString("author_display_name"));
        p.setAuthorAvatarPath(rs.getString("author_avatar_path"));
        p.setLikesCount(rs.getInt("likes_count"));
        p.setCommentsCount(rs.getInt("comments_count"));
        if (currentUserId != null) {
            p.setLikedByCurrentUser(new LikeDao().isLiked(currentUserId, p.getId(), c));
        }
        return p;
    }

    @FunctionalInterface
    private interface ThrowingConsumer<T> {
        void accept(T t) throws SQLException;
    }
}
