package com.melodysphere.dto;

import java.time.LocalDateTime;

public class CommentResponse {
    private Long id;
    private Long userId;
    private Long songId;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private LocalDateTime createTime;
    private String username; // 用户名，用于显示

    public CommentResponse() {}
    
    public CommentResponse(Long id, Long userId, Long songId, Long parentId, 
                          String content, Integer likeCount, LocalDateTime createTime, String username) {
        this.id = id;
        this.userId = userId;
        this.songId = songId;
        this.parentId = parentId;
        this.content = content;
        this.likeCount = likeCount;
        this.createTime = createTime;
        this.username = username;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSongId() {
        return songId;
    }

    public void setSongId(Long songId) {
        this.songId = songId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}