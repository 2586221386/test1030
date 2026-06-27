package com.melodysphere.controller;

import com.melodysphere.entity.Song;
import com.melodysphere.dto.SongRequest;
import com.melodysphere.dto.SongResponse;
import com.melodysphere.service.SongService;
import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "*")
public class SongController {
    
    @Autowired
    private SongService songService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping
    public ResponseEntity<Page<Song>> getAllSongs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs = songService.getAllSongs(pageable);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> getSongById(@PathVariable Long id) {
        Optional<Song> songOptional = songService.getSongById(id);
        
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            SongResponse songResponse = new SongResponse();
            songResponse.setId(song.getId());
            songResponse.setTitle(song.getTitle());
            songResponse.setArtist(song.getArtist());
            songResponse.setAlbum(song.getAlbum());
            songResponse.setUrl(song.getUrl());
            songResponse.setCover(song.getCover());
            songResponse.setLyric(song.getLyric());
            songResponse.setDuration(song.getDuration());
            songResponse.setSize(song.getSize());
            songResponse.setPlayCount(song.getPlayCount());
            songResponse.setLikeCount(song.getLikeCount());
            songResponse.setCreateTime(song.getCreateTime());
            songResponse.setUploadUser(song.getUploadUser()); // 设置上传者ID
            
            return ResponseEntity.ok(songResponse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping
    public ResponseEntity<Song> createSong(@RequestBody SongRequest songRequest,
                                           HttpServletRequest request) {
        // 从JWT中获取用户ID
        Long userId = 1L; // 默认值
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            userId = jwtUtil.getUserIdFromToken(token);
        }
        
        Song song = songService.createSong(songRequest, userId);
        return ResponseEntity.ok(song);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Song> updateSong(@PathVariable Long id, 
                                          @RequestParam(required = false) String title,
                                          @RequestParam(required = false) String artist,
                                          @RequestParam(required = false) String album,
                                          @RequestParam(required = false) String lyric,
                                          @RequestParam(required = false) MultipartFile songFile,
                                          @RequestParam(required = false) MultipartFile coverFile,
                                          HttpServletRequest request) {
        // 从JWT中获取用户ID
        Long userId = 1L; // 默认值
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            userId = jwtUtil.getUserIdFromToken(token);
        }
        
        SongRequest songRequest = new SongRequest();
        songRequest.setTitle(title);
        songRequest.setArtist(artist);
        songRequest.setAlbum(album);
        songRequest.setLyric(lyric);
        
        Song song = songService.updateSongWithFiles(id, songRequest, songFile, coverFile, userId);
        if (song != null) {
            return ResponseEntity.ok(song);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) {
        songService.deleteSong(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<Song>> searchSongs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs = songService.searchSongs(keyword, pageable);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/search/all")
    public ResponseEntity<Page<Song>> searchAllFields(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs = songService.searchAllFields(keyword, pageable);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/album/{albumName}")
    public ResponseEntity<List<Song>> getSongsByAlbum(@PathVariable String albumName) {
        List<Song> songs = songService.getSongsByAlbum(albumName);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/artist/{artistName}")
    public ResponseEntity<List<Song>> getSongsByArtist(@PathVariable String artistName) {
        List<Song> songs = songService.getSongsByArtist(artistName);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/uploader/{uploaderId}")
    public ResponseEntity<List<Song>> getSongsByUploader(@PathVariable Long uploaderId) {
        List<Song> songs = songService.getSongsByUploader(uploaderId);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping("/top-played")
    public ResponseEntity<List<Song>> getTopPlayedSongs(@RequestParam(defaultValue = "4") int limit) {
        List<Song> topSongs = songService.getTopPlayedSongs(limit);
        return ResponseEntity.ok(topSongs);
    }
    
    @GetMapping("/top-liked")
    public ResponseEntity<List<Song>> getTopLikedSongs(@RequestParam(defaultValue = "5") int limit) {
        List<Song> topSongs = songService.getTopLikedSongs(limit);
        return ResponseEntity.ok(topSongs);
    }
    
    @PostMapping("/{id}/play")
    public ResponseEntity<Void> playSong(@PathVariable Long id, 
                                         HttpServletRequest request) {
        // 从JWT中获取用户ID
        Long userId = 1L; // 默认值
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            userId = jwtUtil.getUserIdFromToken(token);
        }
        
        songService.playSong(userId, id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<Void> likeSong(@PathVariable Long id) {
        songService.likeSong(id);
        return ResponseEntity.ok().build();
    }
}