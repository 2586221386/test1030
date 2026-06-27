package com.melodysphere.dto;

import com.melodysphere.entity.Song;

import java.time.LocalDateTime;

public class FavoriteSongResponse {
    private Song song;
    private LocalDateTime favoritedAt;

    public FavoriteSongResponse() {}

    public FavoriteSongResponse(Song song, LocalDateTime favoritedAt) {
        this.song = song;
        this.favoritedAt = favoritedAt;
    }

    // Getters and Setters
    public Song getSong() {
        return song;
    }

    public void setSong(Song song) {
        this.song = song;
    }

    public LocalDateTime getFavoritedAt() {
        return favoritedAt;
    }

    public void setFavoritedAt(LocalDateTime favoritedAt) {
        this.favoritedAt = favoritedAt;
    }
}