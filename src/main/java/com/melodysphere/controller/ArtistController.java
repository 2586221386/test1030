package com.melodysphere.controller;

import com.melodysphere.entity.Song;
import com.melodysphere.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    /**
     * 获取艺术家的所有歌曲
     * @param artistName 艺术家名称
     * @return 歌曲列表
     */
    @GetMapping("/{artistName}/songs")
    public ResponseEntity<List<Song>> getArtistSongs(@PathVariable String artistName) {
        List<Song> songs = artistService.getSongsByArtist(artistName);
        return ResponseEntity.ok(songs);
    }

    /**
     * 获取所有艺术家列表
     * @return 艺术家列表
     */
    @GetMapping
    public ResponseEntity<List<String>> getAllArtists() {
        List<String> artists = artistService.getAllArtists();
        return ResponseEntity.ok(artists);
    }
}