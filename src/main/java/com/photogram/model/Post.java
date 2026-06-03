package com.photogram.model;

import java.time.LocalDateTime;

public class Post {
    private int id;
    private int userId;
    private String imagePath;
    private String caption;
    private LocalDateTime createdAt;

    private String authorUsername;
    private String authorDisplayName;
    private String authorAvatarPath;

    private int likesCount;
    private int commentsCount;
    private boolean likedByCurrentUser;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }

    public String getAuthorDisplayName() { return authorDisplayName; }
    public void setAuthorDisplayName(String authorDisplayName) { this.authorDisplayName = authorDisplayName; }

    public String getAuthorAvatarPath() { return authorAvatarPath; }
    public void setAuthorAvatarPath(String authorAvatarPath) { this.authorAvatarPath = authorAvatarPath; }

    public int getLikesCount() { return likesCount; }
    public void setLikesCount(int likesCount) { this.likesCount = likesCount; }

    public int getCommentsCount() { return commentsCount; }
    public void setCommentsCount(int commentsCount) { this.commentsCount = commentsCount; }

    public boolean isLikedByCurrentUser() { return likedByCurrentUser; }
    public void setLikedByCurrentUser(boolean likedByCurrentUser) { this.likedByCurrentUser = likedByCurrentUser; }

    public String getAuthorPublicName() {
        if (authorDisplayName != null && !authorDisplayName.isBlank()) {
            return authorDisplayName;
        }
        return authorUsername;
    }
}
