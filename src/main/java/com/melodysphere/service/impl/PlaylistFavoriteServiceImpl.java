package com.melodysphere.service.impl;

import com.melodysphere.entity.Playlist;
import com.melodysphere.entity.PlaylistFavorite;
import com.melodysphere.repository.PlaylistFavoriteRepository;
import com.melodysphere.repository.PlaylistRepository;
import com.melodysphere.service.PlaylistFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PlaylistFavoriteServiceImpl implements PlaylistFavoriteService {

    @Autowired
    private PlaylistFavoriteRepository playlistFavoriteRepository;

    @Autowired
    private PlaylistRepository playlistRepository;

    /**
     * 添加收藏的歌单
     */
    @Override
    public PlaylistFavorite addFavoritePlaylist(Long userId, Long playlistId) {
        // 检查歌单和用户是否存在
        Optional<Playlist> playlistOptional = playlistRepository.findById(playlistId);
        if (playlistOptional.isEmpty()) {
            return null;
        }

        // 检查是否已经收藏过这个歌单
        Optional<PlaylistFavorite> existingFavorite = playlistFavoriteRepository.findByUserIdAndPlaylistId(userId, playlistId);
        if (existingFavorite.isPresent()) {
            return existingFavorite.get();
        }

        // 添加收藏的歌单
        PlaylistFavorite favorite = new PlaylistFavorite(userId, playlistId);

        return playlistFavoriteRepository.save(favorite);
    }

    /**
     * 取消收藏的歌单
     */
    @Override
    @Transactional
    public boolean removeFavoritePlaylist(Long userId, Long playlistId) {
        Optional<PlaylistFavorite> favoriteOptional = playlistFavoriteRepository.findByUserIdAndPlaylistId(userId, playlistId);
        if (favoriteOptional.isPresent()) {
            int deleted = playlistFavoriteRepository.deleteByUserIdAndPlaylistId(userId, playlistId);
            return deleted > 0;
        }
        return false;
    }

    /**
     * 获取用户收藏的所有歌单
     */
    @Override
    public List<Long> getFavoritePlaylists(Long userId) {
        List<PlaylistFavorite> favorites = playlistFavoriteRepository.findByUserId(userId);
        return favorites.stream()
                .map(PlaylistFavorite::getPlaylistId)
                .collect(Collectors.toList());
    }

    /**
     * 检查用户是否收藏某个歌单
     */
    @Override
    public boolean isPlaylistFavorited(Long userId, Long playlistId) {
        return playlistFavoriteRepository.findByUserIdAndPlaylistId(userId, playlistId).isPresent();
    }
    
    /**
     * 获取歌单的收藏数
     */
    @Override
    public int getFavoriteCount(Long playlistId) {
        return playlistFavoriteRepository.countByPlaylistId(playlistId);
    }
}