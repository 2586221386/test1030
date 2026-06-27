package com.melodysphere.repository;

import com.melodysphere.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {
    Page<Song> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Song> findByArtistContainingIgnoreCase(String artist, Pageable pageable);
    Page<Song> findByAlbumContainingIgnoreCase(String album, Pageable pageable);
    List<Song> findByUploadUser(Long uploadUser);
    Page<Song> findByStatus(Byte status, Pageable pageable);
    
    // 根据状态统计歌曲数量
    long countByStatus(Byte status);
    
    // 根据创建时间筛选歌曲
    Page<Song> findByCreateTimeAfter(LocalDateTime dateTime, Pageable pageable);
    
    // 根据艺术家名称精确查找歌曲
    List<Song> findByArtistIgnoreCase(String artist);
    Page<Song> findByArtistIgnoreCase(String artist, Pageable pageable);
    
    // 获取所有不同的艺术家名称
    @Query("SELECT DISTINCT s.artist FROM Song s ORDER BY s.artist")
    List<String> findAllArtists();
    
    // 全局搜索 - 搜索歌曲名、艺术家名、专辑名或歌词
    @Query("SELECT s FROM Song s WHERE " +
           "LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.artist) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.album) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.lyric) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Song> findByKeywordInTitleArtistAlbumOrLyric(@Param("keyword") String keyword, Pageable pageable);
    
    // 按播放量降序排列的歌曲
    Page<Song> findAllByOrderByPlayCountDesc(Pageable pageable);
    
    // 按点赞数降序排列的歌曲
    Page<Song> findAllByOrderByLikeCountDesc(Pageable pageable);
    
    // 获取歌曲上传趋势数据
    @Query("SELECT DATE(s.createTime) as date, COUNT(s) as count FROM Song s " +
           "WHERE s.createTime >= :startDate AND s.createTime <= :endDate " +
           "GROUP BY DATE(s.createTime) " +
           "ORDER BY date")
    List<Object[]> findSongUploadTrendData(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate);
    
    // 获取艺术家分布数据
    @Query("SELECT s.artist, COUNT(s) as songCount FROM Song s " +
           "GROUP BY s.artist " +
           "ORDER BY songCount DESC")
    List<Object[]> findArtistDistribution();
    
    // 获取不同艺术家数量
    @Query("SELECT COUNT(DISTINCT s.artist) FROM Song s")
    long countDistinctArtists();
    
    // 统计指定时间之后创建的歌曲数量
    long countByCreateTimeAfter(LocalDateTime dateTime);
}