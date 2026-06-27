package com.melodysphere.repository;

import com.melodysphere.entity.Comment;
import com.melodysphere.dto.CommentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findBySongId(Long songId, Pageable pageable);
    List<Comment> findByUserId(Long userId);
    List<Comment> findBySongIdAndParentIdOrderByCreateTimeDesc(Long songId, Long parentId);
    Page<Comment> findByContentContainingIgnoreCase(String content, Pageable pageable);
    
    @Query("SELECT c FROM Comment c JOIN Song s ON c.songId = s.id WHERE LOWER(s.title) LIKE LOWER(CONCAT('%', :songTitle, '%'))")
    Page<Comment> findBySongTitleContainingIgnoreCase(@Param("songTitle") String songTitle, Pageable pageable);
    
    @Query("SELECT new com.melodysphere.dto.CommentResponse(c.id, c.userId, c.songId, c.parentId, c.content, c.likeCount, c.createTime, u.username) " +
           "FROM Comment c JOIN com.melodysphere.entity.User u ON c.userId = u.id " +
           "WHERE c.songId = :songId")
    Page<CommentResponse> findCommentsWithUsernameBySongId(@Param("songId") Long songId, Pageable pageable);
    
    @Query("SELECT new com.melodysphere.dto.CommentResponse(c.id, c.userId, c.songId, c.parentId, c.content, c.likeCount, c.createTime, u.username) " +
           "FROM Comment c JOIN com.melodysphere.entity.User u ON c.userId = u.id " +
           "WHERE c.songId = :songId AND c.parentId = :parentId " +
           "ORDER BY c.createTime ASC")
    List<CommentResponse> findCommentsWithUsernameBySongIdAndParentId(@Param("songId") Long songId, @Param("parentId") Long parentId);
    
    // 添加根据歌曲ID删除评论的方法
    @Modifying
    @Transactional
    void deleteBySongId(Long songId);
    
    // 添加根据用户ID删除评论的方法
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}