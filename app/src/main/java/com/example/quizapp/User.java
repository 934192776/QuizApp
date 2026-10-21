package com.example.quizapp;

public class User {
    private String userId;
    private String email;
    private String username;
    private String role;  // "admin" 或 "player"

    // 空构造函数（Firebase 需要）
    public User() {
    }

    public User(String userId, String email, String username, String role) {
        this.userId = userId;
        this.email = email;
        this.username = username;
        this.role = role;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}