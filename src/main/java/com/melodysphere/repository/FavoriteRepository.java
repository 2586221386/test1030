package com.melodysphere.repository;

import com.melodysphere.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserId(Long userId);
    Optional<Favorite> findByUserIdAndSongId(Long userId, Long songId);
    @Modifying
    int deleteByUserIdAndSongId(Long userId, Long songId);
    
    // 添加根据歌曲ID删除收藏记录的方法
    @Modifying
    @Transactional
    void deleteBySongId(Long songId);
    
    // 添加根据用户ID删除收藏记录的方法
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}