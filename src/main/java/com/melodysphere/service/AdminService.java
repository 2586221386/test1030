package com.melodysphere.service;

import com.melodysphere.entity.Song;
import com.melodysphere.entity.User;
import com.melodysphere.entity.Playlist;
import com.melodysphere.repository.CommentRepository;
import com.melodysphere.repository.FavoriteRepository;
import com.melodysphere.repository.FollowRepository;
import com.melodysphere.repository.HistoryRepository;
import com.melodysphere.repository.PlaylistFavoriteRepository;
import com.melodysphere.repository.PlaylistRepository;
import com.melodysphere.repository.PlaylistSongRepository;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.repository.UserRepository;
import com.melodysphere.repository.PlaylistSongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    
    @Autowired
    private SongRepository songRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PlaylistRepository playlistRepository;
    
    @Autowired
    private PlaylistSongRepository playlistSongRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private HistoryRepository historyRepository;
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private PlaylistFavoriteRepository playlistFavoriteRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 获取待审核的歌曲
     */
    public Page<Song> getPendingSongs(Pageable pageable) {
        return songRepository.findByStatus((byte) 0, pageable); // 0-待审核
    }
    
    /**
     * 审核歌曲
     */
    public Song reviewSong(Long songId, Byte status, String rejectReason) {
        Optional<Song> songOptional = songRepository.findById(songId);
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            song.setStatus(status); // 1-通过, 2-拒绝
            // 在实际应用中，应该记录拒绝原因
            return songRepository.save(song);
        }
        return null;
    }
    
    /**
     * 删除歌曲
     */
    @Transactional
    public boolean deleteSong(Long songId) {
        Optional<Song> songOptional = songRepository.findById(songId);
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            
            // 删除本地文件
            deleteLocalFiles(song);
            
            // 先删除与歌曲相关的所有数据
            // 删除评论
            commentRepository.deleteBySongId(songId);
            // 删除收藏记录
            favoriteRepository.deleteBySongId(songId);
            // 删除播放历史
            historyRepository.deleteBySongId(songId);
            // 删除歌单中的歌曲
            playlistSongRepository.deleteBySongId(songId);
            
            // 最后删除歌曲本身
            songRepository.deleteById(songId);
            return true;
        }
        return false;
    }
    
    /**
     * 删除本地存储的歌曲文件和封面文件
     */
    private void deleteLocalFiles(Song song) {
        // 删除音频文件
        if (song.getUrl() != null && !song.getUrl().isEmpty()) {
            String filePath = "./static" + song.getUrl();
            File audioFile = new File(filePath);
            if (audioFile.exists()) {
                audioFile.delete();
            }
        }
        
        // 删除封面文件
        if (song.getCover() != null && !song.getCover().isEmpty()) {
            String coverPath = "./static" + song.getCover();
            File coverFile = new File(coverPath);
            if (coverFile.exists()) {
                coverFile.delete();
            }
        }
    }
    
    /**
     * 获取所有歌曲（支持搜索、状态筛选和时间筛选）
     */
    public Page<Song> getAllSongs(Pageable pageable, String keyword, Byte status, String timeFilter) {
        if (keyword != null && !keyword.isEmpty()) {
            // 如果有搜索关键字，按关键字搜索歌曲名、艺术家或专辑
            return songRepository.findByKeywordInTitleArtistAlbumOrLyric(keyword, pageable);
        } else if (status != null) {
            // 如果有状态筛选
            return songRepository.findByStatus(status, pageable);
        } else if (timeFilter != null && !timeFilter.isEmpty()) {
            // 如果有时间筛选
            LocalDateTime startDate = calculateStartDate(timeFilter);
            return songRepository.findByCreateTimeAfter(startDate, pageable);
        } else {
            // 默认返回所有歌曲
            return songRepository.findAll(pageable);
        }
    }
    
    /**
     * 获取所有用户（支持搜索和筛选）
     */
    public Page<User> getAllUsers(Pageable pageable, String keyword, Byte status, String timeFilter) {
        if (keyword != null && !keyword.isEmpty()) {
            // 如果有搜索关键字，按关键字搜索用户名、邮箱或手机号
            return userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                keyword, keyword, keyword, pageable);
        } else if (status != null) {
            // 如果有状态筛选
            return userRepository.findByStatus(status, pageable);
        } else if (timeFilter != null && !timeFilter.isEmpty()) {
            // 如果有时间筛选
            LocalDateTime startDate = calculateStartDate(timeFilter);
            return userRepository.findByCreateTimeAfter(startDate, pageable);
        } else {
            // 默认返回所有用户
            return userRepository.findAll(pageable);
        }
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
    
    /**
     * 根据ID获取用户
     */
    public User getUserById(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        return userOptional.orElse(null);
    }
    
    /**
     * 创建新用户
     */
    public User createUser(User user) {
        // 如果密码为空，设置默认密码
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        } else {
            // 对密码进行加密
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        // 设置默认状态为普通用户
        if (user.getStatus() == null) {
            user.setStatus((byte) 1);
        }
        
        // 设置默认头像
        if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
            user.setAvatar("/avatars/test.jpg");
        }
        
        // 设置创建时间
        if (user.getCreateTime() == null) {
            user.setCreateTime(LocalDateTime.now());
        }
        
        return userRepository.save(user);
    }
    
    /**
     * 更新用户信息
     */
    public User updateUser(Long userId, User updatedUser) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // 更新用户信息
            user.setUsername(updatedUser.getUsername());
            user.setEmail(updatedUser.getEmail());
            user.setPhone(updatedUser.getPhone());
            user.setAvatar(updatedUser.getAvatar());
            user.setBio(updatedUser.getBio());
            
            // 更新用户状态
            if (updatedUser.getStatus() != null) {
                user.setStatus(updatedUser.getStatus());
            }
            
            // 如果密码有更新，则加密新密码
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }
            
            return userRepository.save(user);
        }
        return null;
    }
    
    /**
     * 删除用户
     */
    @Transactional
    public boolean deleteUser(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            // 先删除与用户相关的所有数据
            // 删除用户上传的歌曲（包括相关评论、收藏、播放历史等）
            List<Song> userSongs = songRepository.findByUploadUser(userId);
            for (Song song : userSongs) {
                deleteSong(song.getId());
            }
            
            // 删除用户的评论
            commentRepository.deleteByUserId(userId);
            // 删除用户的收藏记录
            favoriteRepository.deleteByUserId(userId);
            // 删除用户的播放历史
            historyRepository.deleteByUserId(userId);
            // 删除用户的关注关系（包括关注别人和被别人关注）
            followRepository.deleteByUserIdOrFollowUserId(userId, userId);
            // 删除用户创建的歌单（不包括其中的歌曲，因为歌曲已经删除了）
            List<Playlist> userPlaylists = playlistRepository.findByCreatorIdOrderByCreateTime(userId);
            for (Playlist playlist : userPlaylists) {
                // 删除歌单收藏记录
                playlistFavoriteRepository.deleteByPlaylistId(playlist.getId());
            }
            // 删除用户创建的歌单
            playlistRepository.deleteByUserId(userId);
            // 删除用户的歌单收藏记录
            playlistFavoriteRepository.deleteByUserId(userId);
            
            // 最后删除用户本身
            userRepository.deleteById(userId);
            return true;
        }
        return false;
    }
    
    /**
     * 封禁用户
     */
    public User banUser(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // 设置用户状态为封禁状态
            user.setStatus((byte) 2);
            return userRepository.save(user);
        }
        return null;
    }
    
    /**
     * 解封用户
     */
    public User unbanUser(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // 设置用户状态为普通用户
            user.setStatus((byte) 1);
            return userRepository.save(user);
        }
        return null;
    }
    
    /**
     * 重置用户密码
     */
    public User resetUserPassword(Long userId, String newPassword) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setPassword(passwordEncoder.encode(newPassword)); // 加密新密码
            return userRepository.save(user);
        }
        return null;
    }
    
    /**
     * 批量启用用户
     */
    public void bulkEnableUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        for (User user : users) {
            user.setStatus((byte) 1); // 设置为正常用户状态
        }
        userRepository.saveAll(users);
    }
    
    /**
     * 批量禁用用户
     */
    public void bulkDisableUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        for (User user : users) {
            // 确保不封禁管理员
            if (user.getStatus() != 0) {
                user.setStatus((byte) 2); // 设置为封禁状态
            }
        }
        userRepository.saveAll(users);
    }
    
    /**
     * 检查用户是否为管理员
     */
    public boolean isAdmin(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            return user.getStatus() != null && user.getStatus() == 0; // 0-管理员
        }
        return false;
    }
    
    /**
     * 获取热门歌曲榜单（按播放量排序）
     */
    public Page<Song> getPopularSongs(Pageable pageable) {
        return songRepository.findAllByOrderByPlayCountDesc(pageable);
    }
    
    /**
     * 获取歌曲总数
     */
    public Long getTotalSongsCount() {
        return songRepository.count();
    }
    
    /**
     * 获取所有歌单（支持搜索和筛选）
     */
    public Page<Playlist> getAllPlaylists(Pageable pageable, String keyword, Boolean isPublic) {
        if (keyword != null && !keyword.isEmpty()) {
            // 搜索歌单名称
            return playlistRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else if (isPublic != null) {
            // 根据公开状态筛选
            if (isPublic) {
                return playlistRepository.findByIsPublicTrue(pageable);
            } else {
                return playlistRepository.findByIsPublicFalse(pageable);
            }
        } else {
            // 默认返回所有歌单
            return playlistRepository.findAll(pageable);
        }
    }
    
    /**
     * 更新歌单信息
     */
    public Playlist updatePlaylist(Long playlistId, Playlist updatedPlaylist) {
        Optional<Playlist> playlistOptional = playlistRepository.findById(playlistId);
        if (playlistOptional.isPresent()) {
            Playlist playlist = playlistOptional.get();
            // 更新歌单信息
            playlist.setName(updatedPlaylist.getName());
            playlist.setDescription(updatedPlaylist.getDescription());
            playlist.setPublic(updatedPlaylist.getPublic());
            return playlistRepository.save(playlist);
        }
        return null;
    }
    
    /**
     * 更新歌单封面
     */
    public Playlist updatePlaylistCover(Long playlistId, String coverFileName) {
        Optional<Playlist> playlistOptional = playlistRepository.findById(playlistId);
        if (playlistOptional.isPresent()) {
            Playlist playlist = playlistOptional.get();
            // 更新歌单封面
            if (coverFileName != null) {
                playlist.setCover(coverFileName);
            }
            return playlistRepository.save(playlist);
        }
        return null;
    }
    
    /**
     * 删除歌单
     */
    public boolean deletePlaylist(Long playlistId) {
        Optional<Playlist> playlistOptional = playlistRepository.findById(playlistId);
        if (playlistOptional.isPresent()) {
            // 先删除歌单中的歌曲关联记录
            playlistSongRepository.deleteByPlaylistId(playlistId);
            // 再删除歌单
            playlistRepository.deleteById(playlistId);
            return true;
        }
        return false;
    }
    
    /**
     * 获取用户增长统计数据
     */
    public Map<String, Object> getUserGrowthData(int days) {
        Map<String, Object> result = new LinkedHashMap<>();
        
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(days);
        
        // 获取指定时间范围内的用户增长数据
        List<Object[]> userData = userRepository.findUserGrowthData(startDate, endDate);
        
        // 处理数据，按日期分组
        Map<String, Long> userGrowthMap = userData.stream()
            .collect(Collectors.toMap(
                data -> ((java.sql.Date) data[0]).toString(),  // 日期
                data -> (Long) data[1]  // 用户数
            ));
        
        result.put("data", userGrowthMap);
        result.put("total", userRepository.count());
        
        return result;
    }
    
    /**
     * 获取歌曲上传趋势数据
     */
    public Map<String, Object> getSongUploadTrendData(int days) {
        Map<String, Object> result = new LinkedHashMap<>();
        
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(days);
        
        // 获取指定时间范围内的歌曲上传数据
        List<Object[]> songData = songRepository.findSongUploadTrendData(startDate, endDate);
        
        // 处理数据，按日期分组
        Map<String, Long> songUploadMap = songData.stream()
            .collect(Collectors.toMap(
                data -> ((java.sql.Date) data[0]).toString(),  // 日期
                data -> (Long) data[1]  // 歌曲数
            ));
        
        result.put("data", songUploadMap);
        result.put("total", songRepository.count());
        
        return result;
    }
    
    /**
     * 获取艺术家分布数据
     */
    public Map<String, Object> getArtistDistribution() {
        Map<String, Object> result = new LinkedHashMap<>();
        
        // 获取艺术家分布数据
        List<Object[]> artistData = songRepository.findArtistDistribution();
        
        // 处理数据，限制最多显示20个艺术家
        Map<String, Long> artistMap = artistData.stream()
            .limit(20)
            .collect(Collectors.toMap(
                data -> (String) data[0],  // 艺术家名称
                data -> (Long) data[1]  // 歌曲数
            ));
        
        result.put("data", artistMap);
        result.put("totalArtists", songRepository.countDistinctArtists());
        
        return result;
    }
    
    /**
     * 获取综合统计数据
     */
    public Map<String, Object> getStatisticsOverview() {
        Map<String, Object> result = new LinkedHashMap<>();
        
        // 获取各种统计数据
        long totalUsers = userRepository.count();
        long totalSongs = songRepository.count();
        long totalPlaylists = playlistRepository.count();
        long pendingSongs = songRepository.countByStatus((byte) 0);
        
        result.put("totalUsers", totalUsers);
        result.put("totalSongs", totalSongs);
        result.put("totalPlaylists", totalPlaylists);
        result.put("pendingSongs", pendingSongs);
        
        // 计算最近7天的数据增长
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        long newUsers = userRepository.countByCreateTimeAfter(weekAgo);
        long newSongs = songRepository.countByCreateTimeAfter(weekAgo);
        
        result.put("newUsers", newUsers);
        result.put("newSongs", newSongs);
        
        return result;
    }
}