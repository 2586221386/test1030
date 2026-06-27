package com.melodysphere.controller;

import com.melodysphere.entity.Song;
import com.melodysphere.entity.User;
import com.melodysphere.entity.Playlist;
import com.melodysphere.entity.Comment;
import com.melodysphere.dto.AdminSongReviewRequest;
import com.melodysphere.dto.PlaylistWithSongCountDTO;
import com.melodysphere.dto.UserResponse;
import com.melodysphere.repository.CommentRepository;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.repository.PlaylistRepository;
import com.melodysphere.repository.UserRepository;
import com.melodysphere.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private SongRepository songRepository;
    
    @Autowired
    private PlaylistRepository playlistRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    // 确保目录存在
    private static final String AVATAR_UPLOAD_DIR = "./static/avatars/";
    
    /**
     * 获取用户增长统计数据
     */
    @GetMapping("/statistics/user-growth")
    public ResponseEntity<Map<String, Object>> getUserGrowthData(
            @RequestParam(required = false, defaultValue = "30") int days) {
        Map<String, Object> result = adminService.getUserGrowthData(days);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取歌曲上传趋势数据
     */
    @GetMapping("/statistics/song-upload-trend")
    public ResponseEntity<Map<String, Object>> getSongUploadTrendData(
            @RequestParam(required = false, defaultValue = "30") int days) {
        Map<String, Object> result = adminService.getSongUploadTrendData(days);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取艺术家分布数据
     */
    @GetMapping("/statistics/artist-distribution")
    public ResponseEntity<Map<String, Object>> getArtistDistribution() {
        Map<String, Object> result = adminService.getArtistDistribution();
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取综合统计数据
     */
    @GetMapping("/statistics/overview")
    public ResponseEntity<Map<String, Object>> getStatisticsOverview() {
        Map<String, Object> result = adminService.getStatisticsOverview();
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/songs")
    public ResponseEntity<Page<Song>> getAllSongs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Byte status,
            @RequestParam(required = false) String timeFilter) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs;
        
        if (keyword != null && !keyword.isEmpty()) {
            // 如果有搜索关键字，按关键字搜索歌曲名、艺术家或专辑
            songs = songRepository.findByKeywordInTitleArtistAlbumOrLyric(keyword, pageable);
        } else if (status != null) {
            songs = songRepository.findByStatus(status, pageable);
        } else if (timeFilter != null && !timeFilter.isEmpty()) {
            // 如果有时间筛选
            LocalDateTime startDate = calculateStartDate(timeFilter);
            songs = songRepository.findByCreateTimeAfter(startDate, pageable);
        } else {
            songs = songRepository.findAll(pageable);
        }
        
        return ResponseEntity.ok(songs);
    }
    
    /**
     * 根据时间筛选条件计算开始日期
     */
    private LocalDateTime calculateStartDate(String timeFilter) {
        LocalDateTime now = LocalDateTime.now();
        switch (timeFilter) {
            case "week":
                return now.minus(1, ChronoUnit.WEEKS);
            case "month":
                return now.minus(1, ChronoUnit.MONTHS);
            case "threeMonths":
                return now.minus(3, ChronoUnit.MONTHS);
            default:
                return now.minus(1, ChronoUnit.YEARS); // 默认一年
        }
    }
    
    @GetMapping("/songs/pending")
    public ResponseEntity<Page<Song>> getPendingSongs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs = songRepository.findByStatus((byte) 0, pageable); // 0-待审核
        return ResponseEntity.ok(songs);
    }
    
    @PostMapping("/songs/review")
    public ResponseEntity<Song> reviewSong(@RequestBody AdminSongReviewRequest reviewRequest) {
        Song song = adminService.reviewSong(
                reviewRequest.getSongId(), 
                reviewRequest.getStatus(), 
                reviewRequest.getRejectReason());
        
        if (song != null) {
            return ResponseEntity.ok(song);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/songs/{id}")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) {
        boolean deleted = adminService.deleteSong(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 批量审核歌曲
     */
    @PostMapping("/songs/bulk-review")
    public ResponseEntity<?> bulkReviewSongs(@RequestBody List<AdminSongReviewRequest> reviewRequests) {
        try {
            for (AdminSongReviewRequest request : reviewRequests) {
                adminService.reviewSong(request.getSongId(), request.getStatus(), request.getRejectReason());
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("批量审核歌曲失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量删除歌曲
     */
    @DeleteMapping("/songs/bulk-delete")
    public ResponseEntity<?> bulkDeleteSongs(@RequestBody List<Long> songIds) {
        try {
            for (Long songId : songIds) {
                adminService.deleteSong(songId);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("批量删除歌曲失败: " + e.getMessage());
        }
    }
    
    // 用户管理相关接口
    
    /**
     * 获取所有用户（分页）- 支持搜索和筛选
     */
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Byte status,
            @RequestParam(required = false) String timeFilter) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = adminService.getAllUsers(pageable, keyword, status, timeFilter);
        return ResponseEntity.ok(users);
    }
    
    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = adminService.getUserById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 创建新用户
     */
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User newUser = adminService.createUser(user);
        return ResponseEntity.ok(newUser);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updatedUser = adminService.updateUser(id, user);
        if (updatedUser != null) {
            return ResponseEntity.ok(updatedUser);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        boolean deleted = adminService.deleteUser(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 封禁用户
     */
    @PostMapping("/users/{id}/ban")
    public ResponseEntity<User> banUser(@PathVariable Long id) {
        User user = adminService.banUser(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 解封用户
     */
    @PostMapping("/users/{id}/unban")
    public ResponseEntity<User> unbanUser(@PathVariable Long id) {
        User user = adminService.unbanUser(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 重置用户密码
     */
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<User> resetUserPassword(@PathVariable Long id, @RequestParam String newPassword) {
        User user = adminService.resetUserPassword(id, newPassword);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 批量启用用户
     */
    @PostMapping("/users/bulk-enable")
    public ResponseEntity<?> bulkEnableUsers(@RequestBody List<Long> userIds) {
        try {
            adminService.bulkEnableUsers(userIds);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("批量启用用户失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量禁用用户
     */
    @PostMapping("/users/bulk-disable")
    public ResponseEntity<?> bulkDisableUsers(@RequestBody List<Long> userIds) {
        try {
            adminService.bulkDisableUsers(userIds);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("批量禁用用户失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查用户是否为管理员
     */
    @GetMapping("/users/{id}/admin")
    public ResponseEntity<Boolean> isAdmin(@PathVariable Long id) {
        boolean isAdmin = adminService.isAdmin(id);
        return ResponseEntity.ok(isAdmin);
    }
    
    /**
     * 管理员上传用户头像
     */
    @PostMapping("/users/{id}/avatar")
    public ResponseEntity<?> updateUserAvatar(
            @PathVariable Long id,
            @RequestParam("avatar") MultipartFile avatarFile) {
        
        try {
            // 检查用户是否存在
            Optional<User> userOptional = userRepository.findById(id);
            if (!userOptional.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOptional.get();
            
            // 创建目录（如果不存在）
            File uploadDir = new File(AVATAR_UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 生成唯一文件名
            String originalFileName = avatarFile.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String uniqueFileName = "avatar_" + id + "_" + UUID.randomUUID().toString() + fileExtension;
            
            // 保存文件
            Path filePath = Paths.get(AVATAR_UPLOAD_DIR, uniqueFileName);
            Files.copy(avatarFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // 更新用户头像路径
            String avatarUrl = "/avatars/" + uniqueFileName;
            user.setAvatar(avatarUrl);
            User updatedUser = adminService.updateUser(id, user);
            
            // 构建响应
            UserResponse userResponse = new UserResponse();
            userResponse.setId(updatedUser.getId());
            userResponse.setUsername(updatedUser.getUsername());
            userResponse.setEmail(updatedUser.getEmail());
            userResponse.setPhone(updatedUser.getPhone());
            userResponse.setAvatar(updatedUser.getAvatar());
            userResponse.setBio(updatedUser.getBio());
            userResponse.setCreateTime(updatedUser.getCreateTime());
            userResponse.setLastLogin(updatedUser.getLastLogin());
            userResponse.setStatus(updatedUser.getStatus());
            
            return ResponseEntity.ok(userResponse);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("上传头像失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("更新头像失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有歌单（分页）- 支持搜索和筛选
     */
    @GetMapping("/playlists")
    public ResponseEntity<Page<PlaylistWithSongCountDTO>> getAllPlaylists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isPublic) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Playlist> playlists = adminService.getAllPlaylists(pageable, keyword, isPublic);
        
        // 转换为包含歌曲数量的DTO
        Page<PlaylistWithSongCountDTO> playlistDTOs = playlists.map(playlist -> {
            int songCount = playlistRepository.countSongsInPlaylist(playlist.getId());
            return PlaylistWithSongCountDTO.fromPlaylist(playlist, songCount);
        });
        
        return ResponseEntity.ok(playlistDTOs);
    }
    
    /**
     * 获取歌单详情（包含歌曲数量）
     */
    @GetMapping("/playlists/{id}")
    public ResponseEntity<PlaylistWithSongCountDTO> getPlaylistWithSongCount(@PathVariable Long id) {
        Optional<Playlist> playlistOptional = playlistRepository.findById(id);
        if (playlistOptional.isPresent()) {
            Playlist playlist = playlistOptional.get();
            int songCount = playlistRepository.countSongsInPlaylist(id);
            PlaylistWithSongCountDTO dto = PlaylistWithSongCountDTO.fromPlaylist(playlist, songCount);
            return ResponseEntity.ok(dto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 更新歌单信息
     */
    @PutMapping("/playlists/{id}")
    public ResponseEntity<Playlist> updatePlaylist(@PathVariable Long id, @RequestBody Playlist playlist) {
        Playlist updatedPlaylist = adminService.updatePlaylist(id, playlist);
        if (updatedPlaylist != null) {
            return ResponseEntity.ok(updatedPlaylist);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 更新歌单封面
     */
    @PostMapping("/playlists/{id}/cover")
    public ResponseEntity<?> updatePlaylistCover(
            @PathVariable Long id,
            @RequestParam(value = "cover", required = false) MultipartFile coverFile) {
        
        try {
            // 创建目录（如果不存在）
            File uploadDir = new File(AVATAR_UPLOAD_DIR.replace("avatars", "covers"));
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 处理封面文件（如果提供了）
            String coverFileName = null;
            if (coverFile != null && !coverFile.isEmpty()) {
                // 生成唯一文件名
                String originalFileName = coverFile.getOriginalFilename();
                String fileExtension = "";
                if (originalFileName != null && originalFileName.contains(".")) {
                    fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
                }
                String uniqueFileName = "cover_" + id + "_" + UUID.randomUUID().toString() + fileExtension;
                
                // 保存文件
                Path filePath = Paths.get(uploadDir.getPath(), uniqueFileName);
                Files.copy(coverFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                
                coverFileName = "/covers/" + uniqueFileName;
            }
            
            // 更新歌单封面
            Playlist updatedPlaylist = adminService.updatePlaylistCover(id, coverFileName);
            if (updatedPlaylist != null) {
                return ResponseEntity.ok(updatedPlaylist);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.status(500).body("上传封面失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("更新封面失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除歌单
     */
    @DeleteMapping("/playlists/{id}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long id) {
        boolean deleted = adminService.deletePlaylist(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 获取所有评论（分页）- 支持搜索
     */
    @GetMapping("/comments")
    public ResponseEntity<Page<Comment>> getAllComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String searchType) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments;
        
        if (keyword != null && !keyword.isEmpty()) {
            // 根据搜索类型进行不同的搜索
            if ("songTitle".equals(searchType)) {
                // 按歌曲名搜索
                comments = commentRepository.findBySongTitleContainingIgnoreCase(keyword, pageable);
            } else {
                // 默认按评论内容搜索
                comments = commentRepository.findByContentContainingIgnoreCase(keyword, pageable);
            }
        } else {
            comments = commentRepository.findAll(pageable);
        }
        
        return ResponseEntity.ok(comments);
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 批量删除评论
     */
    @DeleteMapping("/comments/bulk-delete")
    public ResponseEntity<?> bulkDeleteComments(@RequestBody List<Long> commentIds) {
        try {
            commentRepository.deleteAllById(commentIds);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("批量删除评论失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/songs/popular")
    public ResponseEntity<Page<Song>> getPopularSongs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs = adminService.getPopularSongs(pageable);
        return ResponseEntity.ok(songs);
    }
    
    /**
     * 获取歌曲总数
     */
    @GetMapping("/songs/count")
    public ResponseEntity<Long> getTotalSongsCount() {
        long count = songRepository.count();
        return ResponseEntity.ok(count);
    }
}