package com.melodysphere.service.impl;

import com.melodysphere.entity.Song;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtistServiceImpl implements ArtistService {

    @Autowired
    private SongRepository songRepository;

    @Override
    public List<Song> getSongsByArtist(String artistName) {
        // 根据艺术家名称查询所有歌曲
        return songRepository.findByArtistIgnoreCase(artistName);
    }

    @Override
    public List<String> getAllArtists() {
        // 获取所有歌曲中的艺术家名称，去重后返回
        return songRepository.findAllArtists();
    }
}