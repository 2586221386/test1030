package com.melodysphere.service;

import com.melodysphere.entity.Playlist;
import com.melodysphere.entity.PlaylistSong;
import com.melodysphere.entity.Song;
import com.melodysphere.dto.PlaylistResponse;
import com.melodysphere.dto.PlaylistWithTotalPlayCountDTO;
import com.melodysphere.repository.PlaylistRepository;
import com.melodysphere.repository.PlaylistSongRepository;
import com.melodysphere.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PlaylistService {
    
    @Autowired
    private PlaylistRepository playlistRepository;
    
    @Autowired
    private PlaylistSongRepository playlistSongRepository;
    
    @Autowired
    private SongRepository songRepository;
    
    /**
     * 创建歌单
     */
    public Playlist createPlaylist(Playlist playlist) {
        return playlistRepository.save(playlist);
    }
    
    /**
     * 获取用户的所有歌单（包含歌曲数量）
     */
    public List<PlaylistResponse> getUserPlaylistsWithSongCount(Long userId) {
        List<Playlist> playlists = playlistRepository.findByCreatorId(userId);
        return playlists.stream().map(playlist -> {
            PlaylistResponse response = new PlaylistResponse();
            response.setId(playlist.getId());
            response.setName(playlist.getName());
            response.setDescription(playlist.getDescription());
            response.setCover(playlist.getCover());
            response.setCreatorId(playlist.getCreatorId());
            response.setPublic(playlist.getPublic());
            response.setCreateTime(playlist.getCreateTime());
            
            // 获取歌单中的歌曲数量
            List<Long> songIds = playlistSongRepository.findSongIdsByPlaylistId(playlist.getId());
            response.setSongCount(songIds != null ? songIds.size() : 0);
            
            return response;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取用户的所有歌单
     */
    public List<Playlist> getUserPlaylists(Long userId) {
        return playlistRepository.findByCreatorId(userId);
    }
    
    /**
     * 分页获取用户歌单
     */
    public Page<Playlist> getUserPlaylists(Long userId, Pageable pageable) {
        return playlistRepository.findByCreatorId(userId, pageable);
    }
    
    /**
     * 获取歌单详情
     */
    public Optional<Playlist> getPlaylistById(Long playlistId) {
        return playlistRepository.findById(playlistId);
    }
    
    /**
     * 更新歌单
     */
    public Playlist updatePlaylist(Playlist playlist) {
        return playlistRepository.save(playlist);
    }
    
    /**
     * 删除歌单
     */
    public void deletePlaylist(Long playlistId) {
        // 先删除歌单中的歌曲关联
        playlistSongRepository.deleteByPlaylistId(playlistId);
        // 再删除歌单
        playlistRepository.deleteById(playlistId);
    }
    
    /**
     * 向歌单添加歌曲
     */
    public PlaylistSong addSongToPlaylist(Long playlistId, Long songId) {
        // 检查歌曲和歌单是否存在
        Optional<Song> songOptional = songRepository.findById(songId);
        Optional<Playlist> playlistOptional = playlistRepository.findById(playlistId);
        
        if (songOptional.isPresent() && playlistOptional.isPresent()) {
            // 检查歌曲是否已经在歌单中
            Optional<PlaylistSong> existing = playlistSongRepository.findByPlaylistIdAndSongId(playlistId, songId);
            if (existing.isPresent()) {
                return existing.get();
            }
            
            // 添加歌曲到歌单
            PlaylistSong playlistSong = new PlaylistSong();
            playlistSong.setPlaylistId(playlistId);
            playlistSong.setSongId(songId);
            // 设置排序
            Integer maxSortOrder = playlistSongRepository.findMaxSortOrderByPlaylistId(playlistId);
            playlistSong.setSortOrder(maxSortOrder != null ? maxSortOrder + 1 : 1);
            
            return playlistSongRepository.save(playlistSong);
        }
        
        return null;
    }
    
    /**
     * 从歌单移除歌曲
     */
    public boolean removeSongFromPlaylist(Long playlistId, Long songId) {
        Optional<PlaylistSong> playlistSongOptional = playlistSongRepository.findByPlaylistIdAndSongId(playlistId, songId);
        if (playlistSongOptional.isPresent()) {
            playlistSongRepository.delete(playlistSongOptional.get());
            return true;
        }
        return false;
    }
    
    /**
     * 获取歌单中的所有歌曲
     */
    public List<Song> getSongsInPlaylist(Long playlistId) {
        List<Long> songIds = playlistSongRepository.findSongIdsByPlaylistId(playlistId);
        return songRepository.findAllById(songIds);
    }
    
    /**
     * 获取公开歌单
     */
    public Page<Playlist> getPublicPlaylists(Pageable pageable) {
        return playlistRepository.findByIsPublicTrue(pageable);
    }
    
    /**
     * 获取播放量最高的歌单（根据歌单中所有歌曲的播放量总和）
     */
    public Page<PlaylistWithTotalPlayCountDTO> getTopPlaylistsByPlayCount(Pageable pageable) {
        Page<Object[]> results = playlistRepository.findTopPlaylistsByTotalPlayCount(pageable);
        
        List<PlaylistWithTotalPlayCountDTO> playlists = results.getContent().stream()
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
            })
            .collect(Collectors.toList());
        
        return new PageImpl<>(playlists, pageable, results.getTotalElements());
    }
}