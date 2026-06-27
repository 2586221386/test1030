package com.melodysphere.controller;

import com.melodysphere.dto.FavoriteSongResponse;
import com.melodysphere.entity.Favorite;
import com.melodysphere.entity.Song;
import com.melodysphere.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @PostMapping
    public ResponseEntity<Favorite> addFavoriteSong(
            @RequestParam Long userId,
            @RequestParam Long songId) {
        Favorite favorite = favoriteService.addFavoriteSong(userId, songId);
        if (favorite != null) {
            return ResponseEntity.ok(favorite);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping
    public ResponseEntity<Void> removeFavoriteSong(
            @RequestParam Long userId,
            @RequestParam Long songId) {
        boolean removed = favoriteService.removeFavoriteSong(userId, songId);
        if (removed) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Song>> getFavoriteSongs(@PathVariable Long userId) {
        List<Song> songs = favoriteService.getFavoriteSongs(userId);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/user/{userId}/with-time")
    public ResponseEntity<List<FavoriteSongResponse>> getFavoriteSongsWithTime(@PathVariable Long userId) {
        List<FavoriteSongResponse> songs = favoriteService.getFavoriteSongsWithTime(userId);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/check")
    public ResponseEntity<Boolean> isSongFavorited(
            @RequestParam Long userId,
            @RequestParam Long songId) {
        boolean isFavorited = favoriteService.isSongFavorited(userId, songId);
        return ResponseEntity.ok(isFavorited);
    }
}