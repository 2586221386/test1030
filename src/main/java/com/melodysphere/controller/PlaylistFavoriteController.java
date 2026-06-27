package com.melodysphere.controller;

import com.melodysphere.entity.PlaylistFavorite;
import com.melodysphere.service.PlaylistFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlist-favorites")
@CrossOrigin(origins = "*")
public class PlaylistFavoriteController {

    @Autowired
    private PlaylistFavoriteService playlistFavoriteService;

    @PostMapping
    public ResponseEntity<PlaylistFavorite> addFavoritePlaylist(
            @RequestParam Long userId,
            @RequestParam Long playlistId) {
        PlaylistFavorite favorite = playlistFavoriteService.addFavoritePlaylist(userId, playlistId);
        if (favorite != null) {
            return ResponseEntity.ok(favorite);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping
    public ResponseEntity<Void> removeFavoritePlaylist(
            @RequestParam Long userId,
            @RequestParam Long playlistId) {
        boolean removed = playlistFavoriteService.removeFavoritePlaylist(userId, playlistId);
        if (removed) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Long>> getFavoritePlaylists(@PathVariable Long userId) {
        List<Long> playlistIds = playlistFavoriteService.getFavoritePlaylists(userId);
        return ResponseEntity.ok(playlistIds);
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> isPlaylistFavorited(
            @RequestParam Long userId,
            @RequestParam Long playlistId) {
        boolean isFavorited = playlistFavoriteService.isPlaylistFavorited(userId, playlistId);
        return ResponseEntity.ok(isFavorited);
    }
    
    @GetMapping("/count/{playlistId}")
    public ResponseEntity<Integer> getFavoriteCount(@PathVariable Long playlistId) {
        int count = playlistFavoriteService.getFavoriteCount(playlistId);
        return ResponseEntity.ok(count);
    }
}