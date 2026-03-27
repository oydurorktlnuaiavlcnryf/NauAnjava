package com.nauan.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity @Table(name = "comments")
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "recipe_id") private int recipeId;
    @Column(name = "user_id") private int userId;
    @Column(columnDefinition = "TEXT") private String content;
    @Column(name = "created_at", updatable = false) private Timestamp createdAt;
    @Transient private String userName;
    @PrePersist protected void onCreate() { createdAt = new Timestamp(System.currentTimeMillis()); }

    public Comment() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRecipeId() { return recipeId; }
    public void setRecipeId(int recipeId) { this.recipeId = recipeId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Timestamp getCreatedAt() { return createdAt; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
