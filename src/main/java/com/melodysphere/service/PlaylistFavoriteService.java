package com.melodysphere.service;

import com.melodysphere.entity.PlaylistFavorite;
import java.util.List;

public interface PlaylistFavoriteService {
    /**
     * 添加收藏的歌单
     */
    PlaylistFavorite addFavoritePlaylist(Long userId, Long playlistId);

    /**
     * 取消收藏的歌单
     */
    boolean removeFavoritePlaylist(Long userId, Long playlistId);

    /**
     * 获取用户收藏的所有歌单
     */
    List<Long> getFavoritePlaylists(Long userId);

    /**
     * 检查用户是否收藏某个歌单
     */
    boolean isPlaylistFavorited(Long userId, Long playlistId);
    
    /**
     * 获取歌单的收藏数
     */
    int getFavoriteCount(Long playlistId);
}