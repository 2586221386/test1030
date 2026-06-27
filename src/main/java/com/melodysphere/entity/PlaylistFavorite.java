package com.melodysphere.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "playlist_favorite")
public class PlaylistFavorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "playlist_id", nullable = false)
    private Long playlistId;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // Constructors
    public PlaylistFavorite() {}

    public PlaylistFavorite(Long userId, Long playlistId) {
        this.userId = userId;
        this.playlistId = playlistId;
        this.createTime = LocalDateTime.now();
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

    public Long getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(Long playlistId) {
        this.playlistId = playlistId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}