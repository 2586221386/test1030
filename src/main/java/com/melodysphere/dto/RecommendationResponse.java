package com.melodysphere.dto;

import java.util.List;

public class RecommendationResponse {
    private List<SongResponse> dailyRecommendations;
    private List<PlaylistResponse> popularPlaylists;
    private List<SongResponse> popularSongs;

    // Getters and Setters
    public List<SongResponse> getDailyRecommendations() {
        return dailyRecommendations;
    }

    public void setDailyRecommendations(List<SongResponse> dailyRecommendations) {
        this.dailyRecommendations = dailyRecommendations;
    }

    public List<PlaylistResponse> getPopularPlaylists() {
        return popularPlaylists;
    }

    public void setPopularPlaylists(List<PlaylistResponse> popularPlaylists) {
        this.popularPlaylists = popularPlaylists;
    }

    public List<SongResponse> getPopularSongs() {
        return popularSongs;
    }

    public void setPopularSongs(List<SongResponse> popularSongs) {
        this.popularSongs = popularSongs;
    }
}