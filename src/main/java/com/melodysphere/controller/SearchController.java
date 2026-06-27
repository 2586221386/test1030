package com.melodysphere.controller;

import com.melodysphere.entity.Song;
import com.melodysphere.entity.Playlist;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.repository.PlaylistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class SearchController {

    @Autowired
    private SongRepository songRepository;
    
    @Autowired
    private PlaylistRepository playlistRepository;
    
    /**
     * 获取所有艺术家列表
     */
    @GetMapping("/artists/all")
    public ResponseEntity<List<String>> getAllArtists() {
        List<String> artists = songRepository.findAllArtists();
        return ResponseEntity.ok(artists);
    }
    
    /**
     * 综合搜索接口
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> searchAll(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        
        Map<String, Object> result = new HashMap<>();
        
        // 搜索歌曲
        Page<Song> songs = songRepository.findByTitleContainingIgnoreCase(keyword, pageable);
        result.put("songs", songs);
        
        // 搜索艺术家
        Page<Song> artists = songRepository.findByArtistContainingIgnoreCase(keyword, pageable);
        // 去重，按艺术家名称分组，每个艺术家只返回一条记录，并使用该艺术家的一首歌曲的封面作为头像
        List<Song> uniqueArtists = artists.getContent().stream()
                .collect(Collectors.toMap(Song::getArtist, song -> song, (existing, replacement) -> existing))
                .values()
                .stream()
                .collect(Collectors.toList());
        Page<Song> uniqueArtistsPage = new PageImpl<>(uniqueArtists, pageable, uniqueArtists.size());
        result.put("artists", uniqueArtistsPage);
        
        // 搜索专辑
        Page<Song> albums = songRepository.findByAlbumContainingIgnoreCase(keyword, pageable);
        // 去重，按专辑名称分组，每个专辑只返回一条记录
        List<Song> uniqueAlbums = albums.getContent().stream()
                .collect(Collectors.toMap(Song::getAlbum, song -> song, (existing, replacement) -> existing))
                .values()
                .stream()
                .collect(Collectors.toList());
        Page<Song> uniqueAlbumsPage = new PageImpl<>(uniqueAlbums, pageable, uniqueAlbums.size());
        result.put("albums", uniqueAlbumsPage);
        
        // 搜索歌单
        Page<Playlist> playlists = playlistRepository.findByNameContainingIgnoreCase(keyword, pageable);
        result.put("playlists", playlists);
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 搜索歌曲
     */
    @GetMapping("/songs")
    public ResponseEntity<Page<Song>> searchSongs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songs = songRepository.findByTitleContainingIgnoreCase(keyword, pageable);
        return ResponseEntity.ok(songs);
    }
    
    /**
     * 搜索艺术家
     */
    @GetMapping("/artists")
    public ResponseEntity<Page<Song>> searchArtists(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> artistSongs = songRepository.findByArtistContainingIgnoreCase(keyword, pageable);
        
        // 去重，按艺术家名称分组，每个艺术家只返回一条记录，并使用该艺术家的一首歌曲的封面作为头像
        List<Song> uniqueArtists = artistSongs.getContent().stream()
                .collect(Collectors.toMap(Song::getArtist, song -> song, (existing, replacement) -> existing))
                .values()
                .stream()
                .collect(Collectors.toList());
        
        Page<Song> uniqueArtistsPage = new PageImpl<>(uniqueArtists, pageable, uniqueArtists.size());
        return ResponseEntity.ok(uniqueArtistsPage);
    }
    
    /**
     * 搜索专辑
     */
    @GetMapping("/albums")
    public ResponseEntity<Page<Song>> searchAlbums(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> albumSongs = songRepository.findByAlbumContainingIgnoreCase(keyword, pageable);
        
        // 去重，按专辑名称分组，每个专辑只返回一条记录
        List<Song> uniqueAlbums = albumSongs.getContent().stream()
                .collect(Collectors.toMap(Song::getAlbum, song -> song, (existing, replacement) -> existing))
                .values()
                .stream()
                .collect(Collectors.toList());
        
        Page<Song> uniqueAlbumsPage = new PageImpl<>(uniqueAlbums, pageable, uniqueAlbums.size());
        return ResponseEntity.ok(uniqueAlbumsPage);
    }
    
    /**
     * 搜索歌单
     */
    @GetMapping("/playlists")
    public ResponseEntity<Page<Playlist>> searchPlaylists(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Playlist> playlists = playlistRepository.findByNameContainingIgnoreCase(keyword, pageable);
        return ResponseEntity.ok(playlists);
    }
}