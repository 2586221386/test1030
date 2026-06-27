package com.melodysphere.controller;

import com.melodysphere.entity.Playlist;
import com.melodysphere.entity.PlaylistSong;
import com.melodysphere.entity.Song;
import com.melodysphere.dto.PlaylistResponse;
import com.melodysphere.dto.PlaylistWithTotalPlayCountDTO;
import com.melodysphere.service.PlaylistService;
import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/playlists")
@CrossOrigin(origins = "*")
public class PlaylistController {
    
    private static final Logger logger = LoggerFactory.getLogger(PlaylistController.class);
    
    @Autowired
    private PlaylistService playlistService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // 确保目录存在
    private static final String UPLOAD_DIR = "./static/";

    @PostMapping
    public ResponseEntity<Playlist> createPlaylist(@RequestBody Playlist playlist,
                                                   HttpServletRequest request) {
        // 从JWT中获取用户ID
        Long userId = 1L; // 默认值
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            userId = jwtUtil.getUserIdFromToken(token);
        }
        
        // 确保创建者ID是当前用户ID
        playlist.setCreatorId(userId);
        
        // 设置创建时间
        playlist.setCreateTime(LocalDateTime.now());
        
        Playlist createdPlaylist = playlistService.createPlaylist(playlist);
        return ResponseEntity.ok(createdPlaylist);
    }
    
    @PostMapping("/cover")
    public ResponseEntity<?> createPlaylistWithCover(
            @RequestParam("name") String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "isPublic", defaultValue = "true") Boolean isPublic,
            @RequestParam(value = "cover", required = false) MultipartFile coverFile,
            HttpServletRequest request) {
        
        logger.info("Received playlist creation request: name={}", name);
        
        try {
            // 从JWT中获取用户ID
            Long userId = 1L; // 默认值
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                userId = jwtUtil.getUserIdFromToken(token);
            }

            // 创建目录（如果不存在）
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 处理封面文件（如果提供了）
            String coverFileName = "/covers/test.jpg"; // 默认封面
            if (coverFile != null && !coverFile.isEmpty()) {
                logger.info("Cover file: name={}, size={}", coverFile.getOriginalFilename(), coverFile.getSize());
                coverFileName = saveFile(coverFile, "covers");
                if (coverFileName != null) {
                    coverFileName = "/covers/" + coverFileName;
                } else {
                    coverFileName = "/covers/test.jpg"; // 保存失败时使用默认封面
                }
                logger.info("Cover file saved as: {}", coverFileName);
            }

            // 创建歌单记录
            Playlist playlist = new Playlist();
            playlist.setName(name);
            playlist.setDescription(description);
            playlist.setPublic(isPublic);
            playlist.setCreatorId(userId);
            playlist.setCover(coverFileName);
            playlist.setCreateTime(LocalDateTime.now());

            // 保存到数据库
            Playlist createdPlaylist = playlistService.createPlaylist(playlist);
            
            logger.info("Playlist saved to database with ID: {}", createdPlaylist.getId());

            return ResponseEntity.ok(createdPlaylist);
        } catch (Exception e) {
            logger.error("Playlist creation failed", e);
            return ResponseEntity.status(500).body("创建歌单失败: " + e.getMessage());
        }
    }
    
    private String saveFile(MultipartFile file, String subDir) {
        try {
            // 创建子目录（如果不存在）
            Path subDirPath = Paths.get(UPLOAD_DIR, subDir);
            if (!Files.exists(subDirPath)) {
                Files.createDirectories(subDirPath);
            }

            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // 保存文件
            Path filePath = subDirPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return uniqueFileName;
        } catch (IOException e) {
            logger.error("Failed to save file", e);
            return null;
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Playlist>> getUserPlaylists(@PathVariable Long userId) {
        List<Playlist> playlists = playlistService.getUserPlaylists(userId);
        return ResponseEntity.ok(playlists);
    }
    
    @GetMapping("/user/{userId}/with-songs")
    public ResponseEntity<List<PlaylistResponse>> getUserPlaylistsWithSongCount(@PathVariable Long userId) {
        List<PlaylistResponse> playlists = playlistService.getUserPlaylistsWithSongCount(userId);
        return ResponseEntity.ok(playlists);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Playlist> getPlaylistById(@PathVariable Long id) {
        Optional<Playlist> playlistOptional = playlistService.getPlaylistById(id);
        if (playlistOptional.isPresent()) {
            return ResponseEntity.ok(playlistOptional.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Playlist> updatePlaylist(@PathVariable Long id, @RequestBody Playlist playlist) {
        playlist.setId(id);
        Playlist updatedPlaylist = playlistService.updatePlaylist(playlist);
        return ResponseEntity.ok(updatedPlaylist);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long id) {
        playlistService.deletePlaylist(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/songs")
    public ResponseEntity<PlaylistSong> addSongToPlaylist(
            @PathVariable Long id,
            @RequestParam Long songId) {
        PlaylistSong playlistSong = playlistService.addSongToPlaylist(id, songId);
        if (playlistSong != null) {
            return ResponseEntity.ok(playlistSong);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}/songs")
    public ResponseEntity<Void> removeSongFromPlaylist(
            @PathVariable Long id,
            @RequestParam Long songId) {
        boolean removed = playlistService.removeSongFromPlaylist(id, songId);
        if (removed) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{id}/songs")
    public ResponseEntity<List<Song>> getSongsInPlaylist(@PathVariable Long id) {
        List<Song> songs = playlistService.getSongsInPlaylist(id);
        return ResponseEntity.ok(songs);
    }
    
    @GetMapping
    public ResponseEntity<Page<Playlist>> getPublicPlaylists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Playlist> playlists = playlistService.getPublicPlaylists(pageable);
        return ResponseEntity.ok(playlists);
    }
    
    /**
     * 获取播放量最高的歌单
     */
    @GetMapping("/top-playlists")
    public ResponseEntity<Page<PlaylistWithTotalPlayCountDTO>> getTopPlaylistsByPlayCount(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PlaylistWithTotalPlayCountDTO> playlists = playlistService.getTopPlaylistsByPlayCount(pageable);
        return ResponseEntity.ok(playlists);
    }
}