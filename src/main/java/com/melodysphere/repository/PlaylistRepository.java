package com.melodysphere.repository;

import com.melodysphere.entity.Playlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    Page<Playlist> findByCreatorId(Long creatorId, Pageable pageable);
    List<Playlist> findByCreatorId(Long creatorId);
    Page<Playlist> findByIsPublicTrue(Pageable pageable);
    
    @Query("SELECT p FROM Playlist p WHERE p.isPublic = false")
    Page<Playlist> findByIsPublicFalse(Pageable pageable);
    
    // 添加搜索歌单的方法
    Page<Playlist> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    // 统计歌单中歌曲数量的方法
    @Query("SELECT COUNT(ps) FROM PlaylistSong ps WHERE ps.playlistId = ?1")
    int countSongsInPlaylist(Long playlistId);
    
    // 添加根据创建者和公开状态查询的方法
    Page<Playlist> findByCreatorIdAndIsPublic(Long creatorId, Boolean isPublic, Pageable pageable);
    
    // 获取播放量最高的歌单（通过计算歌单中所有歌曲的播放量总和）
    @Query("SELECT p.id as id, p.name as name, p.description as description, p.cover as cover, p.creatorId as creatorId, p.isPublic as isPublic, p.createTime as createTime, COUNT(ps) as songCount, COALESCE(SUM(s.playCount), 0) as totalPlayCount FROM Playlist p LEFT JOIN PlaylistSong ps ON p.id = ps.playlistId LEFT JOIN Song s ON ps.songId = s.id WHERE p.isPublic = true GROUP BY p.id, p.name, p.description, p.cover, p.creatorId, p.isPublic, p.createTime ORDER BY COALESCE(SUM(s.playCount), 0) DESC")
    Page<Object[]> findTopPlaylistsByTotalPlayCount(Pageable pageable);
    
    // 添加根据用户ID删除歌单的方法
    @Modifying
    @Transactional
    @Query("DELETE FROM Playlist p WHERE p.creatorId = ?1")
    void deleteByUserId(Long userId);
    
    // 添加根据用户ID查找歌单的方法
    List<Playlist> findByCreatorIdOrderByCreateTime(Long creatorId);
}