package com.melodysphere.service;

import com.melodysphere.entity.History;
import com.melodysphere.entity.Song;
import com.melodysphere.repository.HistoryRepository;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.dto.HistoryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HistoryService {
    
    @Autowired
    private HistoryRepository historyRepository;
    
    @Autowired
    private SongRepository songRepository;
    
    /**
     * 记录歌曲播放历史
     */
    public History recordPlayHistory(Long userId, Long songId) {
        // 检查歌曲是否存在
        if (!songRepository.existsById(songId)) {
            return null;
        }
        
        // 创建播放历史记录
        History history = new History();
        history.setUserId(userId);
        history.setSongId(songId);
        
        return historyRepository.save(history);
    }
    
    /**
     * 获取用户的播放历史（分页）
     */
    public Page<HistoryResponse> getUserPlayHistory(Long userId, Pageable pageable) {
        Page<History> historyPage = historyRepository.findByUserIdOrderByPlayedAtDesc(userId, pageable);
        
        List<HistoryResponse> historyResponses = historyPage.getContent().stream().map(history -> {
            HistoryResponse response = new HistoryResponse();
            response.setId(history.getId());
            response.setUserId(history.getUserId());
            response.setSongId(history.getSongId());
            response.setPlayedAt(history.getPlayedAt());
            
            // 获取歌曲信息
            Song song = songRepository.findById(history.getSongId()).orElse(null);
            if (song != null) {
                response.setSongTitle(song.getTitle());
                response.setSongArtist(song.getArtist());
                response.setSongAlbum(song.getAlbum());
                response.setSongCover(song.getCover());
                response.setSongDuration(song.getDuration());
            }
            
            return response;
        }).collect(Collectors.toList());
        
        return new PageImpl<>(historyResponses, pageable, historyPage.getTotalElements());
    }
    
    /**
     * 获取用户播放历史中的歌曲详情
     */
    public List<Song> getUserPlayedSongs(Long userId) {
        Page<History> historyPage = historyRepository.findByUserIdOrderByPlayedAtDesc(userId, Pageable.unpaged());
        List<Long> songIds = historyPage.getContent().stream()
                .map(History::getSongId)
                .distinct() // 去重，只获取不同的歌曲
                .collect(Collectors.toList()); // 使用collect(Collectors.toList())替代toList()
        
        return songRepository.findAllById(songIds);
    }
}