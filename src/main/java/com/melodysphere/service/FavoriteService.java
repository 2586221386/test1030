package com.melodysphere.service;

import com.melodysphere.dto.FavoriteSongResponse;
import com.melodysphere.entity.Favorite;
import com.melodysphere.entity.Song;
import com.melodysphere.repository.FavoriteRepository;
import com.melodysphere.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private SongRepository songRepository;
    
    /**
     * 添加收藏的歌曲
     */
    public Favorite addFavoriteSong(Long userId, Long songId) {
        // 检查歌曲和用户是否存在
        Optional<Song> songOptional = songRepository.findById(songId);
        if (songOptional.isEmpty()) {
            return null;
        }
        
        // 检查是否已经收藏过这首歌
        Optional<Favorite> existingFavorite = favoriteRepository.findByUserIdAndSongId(userId, songId);
        if (existingFavorite.isPresent()) {
            return existingFavorite.get();
        }
        
        // 添加收藏的歌曲
        Favorite favorite = new Favorite(userId, songId);
        
        return favoriteRepository.save(favorite);
    }
    
    /**
     * 取消收藏的歌曲
     */
    @Transactional
    public boolean removeFavoriteSong(Long userId, Long songId) {
        Optional<Favorite> favoriteOptional = favoriteRepository.findByUserIdAndSongId(userId, songId);
        if (favoriteOptional.isPresent()) {
            int deleted = favoriteRepository.deleteByUserIdAndSongId(userId, songId);
            return deleted > 0;
        }
        return false;
    }
    
    /**
     * 获取用户收藏的所有歌曲及收藏时间
     */
    public List<FavoriteSongResponse> getFavoriteSongsWithTime(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserId(userId);
        
        return favorites.stream()
                .map(favorite -> {
                    Song song = songRepository.findById(favorite.getSongId()).orElse(null);
                    return new FavoriteSongResponse(song, favorite.getCreateTime());
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 获取用户收藏的所有歌曲
     */
    public List<Song> getFavoriteSongs(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserId(userId);
        List<Long> songIds = favorites.stream()
                .map(Favorite::getSongId)
                .collect(Collectors.toList());
        
        return songRepository.findAllById(songIds);
    }
    
    /**
     * 检查用户是否收藏某首歌曲
     */
    public boolean isSongFavorited(Long userId, Long songId) {
        return favoriteRepository.findByUserIdAndSongId(userId, songId).isPresent();
    }
}