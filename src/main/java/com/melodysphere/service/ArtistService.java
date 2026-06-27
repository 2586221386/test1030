package com.melodysphere.service;

import com.melodysphere.entity.Song;

import java.util.List;

public interface ArtistService {
    
    /**
     * 根据艺术家名称获取所有歌曲
     * @param artistName 艺术家名称
     * @return 歌曲列表
     */
    List<Song> getSongsByArtist(String artistName);
    
    /**
     * 获取所有艺术家列表
     * @return 艺术家名称列表
     */
    List<String> getAllArtists();
}