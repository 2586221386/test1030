package com.melodysphere.controller;

import com.melodysphere.entity.History;
import com.melodysphere.entity.Song;
import com.melodysphere.dto.HistoryResponse;
import com.melodysphere.service.HistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class HistoryController {
    
    @Autowired
    private HistoryService historyService;
    
    @PostMapping
    public ResponseEntity<History> recordPlayHistory(
            @RequestParam Long userId,
            @RequestParam Long songId) {
        History history = historyService.recordPlayHistory(userId, songId);
        if (history != null) {
            return ResponseEntity.ok(history);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<HistoryResponse>> getUserPlayHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<HistoryResponse> historyPage = historyService.getUserPlayHistory(userId, pageable);
        return ResponseEntity.ok(historyPage);
    }
    
    @GetMapping("/user/{userId}/songs")
    public ResponseEntity<List<Song>> getUserPlayedSongs(@PathVariable Long userId) {
        List<Song> songs = historyService.getUserPlayedSongs(userId);
        return ResponseEntity.ok(songs);
    }
}