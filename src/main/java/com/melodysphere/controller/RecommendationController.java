package com.melodysphere.controller;

import com.melodysphere.entity.Song;
import com.melodysphere.dto.PlaylistWithSongCountDTO;
import com.melodysphere.dto.PlaylistWithTotalPlayCountDTO;
import com.melodysphere.dto.RecommendationResponse;
import com.melodysphere.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {
    
    @Autowired
    private RecommendationService recommendationService;
    
    @GetMapping("/daily")
    public ResponseEntity<List<Song>> getDailyRecommendations(
            @RequestParam(defaultValue = "10") int limit) {
        List<Song> recommendations = recommendationService.getDailyRecommendedSongs(limit);
        return ResponseEntity.ok(recommendations);
    }
    
    @GetMapping("/playlists")
    public ResponseEntity<List<PlaylistWithTotalPlayCountDTO>> getPopularPlaylists(
            @RequestParam(defaultValue = "10") int limit) {
        List<PlaylistWithTotalPlayCountDTO> playlists = recommendationService.getPopularPlaylists(limit);
        return ResponseEntity.ok(playlists);
    }
    
    @GetMapping("/songs")
    public ResponseEntity<List<Song>> getPopularSongs(
            @RequestParam(defaultValue = "10") int limit) {
        List<Song> songs = recommendationService.getPopularSongs(limit);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Song>> getUserRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<Song> recommendations = recommendationService.getRecommendedSongsForUser(userId, limit);
        return ResponseEntity.ok(recommendations);
    }
}