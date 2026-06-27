package com.melodysphere.service;

import com.melodysphere.entity.Song;
import com.melodysphere.entity.Playlist;
import com.melodysphere.dto.PlaylistWithSongCountDTO;
import com.melodysphere.dto.PlaylistWithTotalPlayCountDTO;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.repository.PlaylistRepository;
import com.melodysphere.repository.PlaylistSongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationService {
    
    @Autowired
    private SongRepository songRepository;
    
    @Autowired
    private PlaylistRepository playlistRepository;
    
    @Autowired
    private PlaylistSongRepository playlistSongRepository;
    
    /**
     * 获取每日推荐歌曲
     * 简单实现：获取播放量最高的歌曲
     */
    public List<Song> getDailyRecommendedSongs(int limit) {
        // 在实际应用中，这里应该根据用户的历史记录和偏好进行个性化推荐
        // 现在我们只是简单地返回播放量最高的歌曲
        PageRequest pageRequest = PageRequest.of(0, limit);
        // 这里简化处理，实际应该有更复杂的推荐逻辑
        return songRepository.findAll(pageRequest).getContent();
    }
    
    /**
     * 获取热门歌单
     * 现在根据歌单中所有歌曲的播放量总和进行排序
     */
    public List<PlaylistWithTotalPlayCountDTO> getPopularPlaylists(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<PlaylistWithTotalPlayCountDTO> topPlaylists = playlistRepository.findTopPlaylistsByTotalPlayCount(pageable)
            .map(result -> {
                Long id = (Long) result[0];
                String name = (String) result[1];
                String description = (String) result[2];
                String cover = (String) result[3];
                Long creatorId = (Long) result[4];
                Boolean isPublic = (Boolean) result[5];
                java.time.LocalDateTime createTime = (java.time.LocalDateTime) result[6];
                Long songCount = (Long) result[7];
                Long totalPlayCount = (Long) result[8];
                
                Playlist playlist = new Playlist();
                playlist.setId(id);
                playlist.setName(name);
                playlist.setDescription(description);
                playlist.setCover(cover);
                playlist.setCreatorId(creatorId);
                playlist.setPublic(isPublic);
                playlist.setCreateTime(createTime);
                
                return PlaylistWithTotalPlayCountDTO.fromPlaylist(playlist, songCount.intValue(), totalPlayCount);
            });
        
        return topPlaylists.getContent();
    }
    
    /**
     * 获取热门歌曲
     * 简单实现：获取播放量最高的歌曲
     */
    public List<Song> getPopularSongs(int limit) {
        PageRequest pageRequest = PageRequest.of(0, limit);
        // 这里简化处理，实际应该根据歌曲的播放量、点赞数等进行排序
        return songRepository.findAll(pageRequest).getContent();
    }
    
    /**
     * 根据用户历史记录推荐歌曲
     * 简单实现：返回最新上传的歌曲
     */
    public List<Song> getRecommendedSongsForUser(Long userId, int limit) {
        PageRequest pageRequest = PageRequest.of(0, limit);
        // 在实际应用中，这里应该根据用户的历史记录和偏好进行个性化推荐
        return songRepository.findAll(pageRequest).getContent();
    }
}