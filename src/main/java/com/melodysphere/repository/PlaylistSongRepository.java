package com.melodysphere.repository;

import com.melodysphere.entity.PlaylistSong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Long> {
    List<PlaylistSong> findByPlaylistId(Long playlistId);
    List<PlaylistSong> findBySongId(Long songId);
    void deleteByPlaylistIdAndSongId(Long playlistId, Long songId);
    
    // 添加缺失的方法
    void deleteByPlaylistId(Long playlistId);
    Optional<PlaylistSong> findByPlaylistIdAndSongId(Long playlistId, Long songId);
    
    @Query("SELECT MAX(ps.sortOrder) FROM PlaylistSong ps WHERE ps.playlistId = ?1")
    Integer findMaxSortOrderByPlaylistId(Long playlistId);
    
    @Query("SELECT ps.songId FROM PlaylistSong ps WHERE ps.playlistId = ?1")
    List<Long> findSongIdsByPlaylistId(Long playlistId);
    
    // 添加统计歌单中歌曲数量的方法
    @Query("SELECT COUNT(ps) FROM PlaylistSong ps WHERE ps.playlistId = ?1")
    int countByPlaylistId(Long playlistId);
    
    // 添加根据歌曲ID删除歌单歌曲关联记录的方法
    @Modifying
    @Transactional
    void deleteBySongId(Long songId);
}