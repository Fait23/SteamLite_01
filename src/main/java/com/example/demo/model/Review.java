package com.example.demo.model;

import java.time.LocalDateTime;

public class Review extends BaseEntity {
    private int gameId;
    private int userId;
    private String username;
    private int score;
    private String comment;
    private LocalDateTime createdAt;

    public Review() {
    }

    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public double getRating() { return score / 2.0; }

    public String getRatingStars() {
        int fullStars = score / 2;
        boolean halfStar = score % 2 != 0;
        return "★".repeat(fullStars) + (halfStar ? "½" : "") + "☆".repeat(5 - fullStars - (halfStar ? 1 : 0));
    }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}