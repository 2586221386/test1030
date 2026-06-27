package com.melodysphere.repository;

import com.melodysphere.entity.History;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<History, Long> {
    Page<History> findByUserIdOrderByPlayedAtDesc(Long userId, Pageable pageable);
    List<History> findByUserIdAndSongId(Long userId, Long songId);
    
    // 添加根据歌曲ID删除播放历史的方法
    @Modifying
    @Transactional
    void deleteBySongId(Long songId);
    
    // 添加根据用户ID删除播放历史的方法
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}