package com.melodysphere.repository;

import com.melodysphere.entity.PlaylistFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistFavoriteRepository extends JpaRepository<PlaylistFavorite, Long> {
    List<PlaylistFavorite> findByUserId(Long userId);
    Optional<PlaylistFavorite> findByUserIdAndPlaylistId(Long userId, Long playlistId);
    
    @Modifying
    @Transactional
    int deleteByUserIdAndPlaylistId(Long userId, Long playlistId);
    
    // 添加根据歌单ID删除收藏记录的方法
    @Modifying
    @Transactional
    void deleteByPlaylistId(Long playlistId);
    
    // 查询某个歌单的收藏数量
    int countByPlaylistId(Long playlistId);
    
    // 添加根据用户ID删除收藏记录的方法
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}