package com.melodysphere.service;

import com.melodysphere.entity.Comment;
import com.melodysphere.repository.CommentRepository;
import com.melodysphere.dto.CommentRequest;
import com.melodysphere.dto.CommentResponse;
import com.melodysphere.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Page<CommentResponse> getCommentsBySongId(Long songId, Pageable pageable) {
        return commentRepository.findCommentsWithUsernameBySongId(songId, pageable);
    }
    
    public List<Comment> getCommentsByUserId(Long userId) {
        return commentRepository.findByUserId(userId);
    }
    
    public List<CommentResponse> getRepliesByCommentId(Long songId, Long parentId) {
        return commentRepository.findCommentsWithUsernameBySongIdAndParentId(songId, parentId);
    }
    
    public Comment createComment(CommentRequest commentRequest, Long userId) {
        // 使用带参数的构造函数确保createTime被正确设置
        Comment comment = new Comment(userId, commentRequest.getSongId(), commentRequest.getContent());
        comment.setParentId(commentRequest.getParentId() != null ? commentRequest.getParentId() : 0L);
        
        return commentRepository.save(comment);
    }
    
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
    
    public void likeComment(Long id) {
        Optional<Comment> commentOptional = commentRepository.findById(id);
        if (commentOptional.isPresent()) {
            Comment comment = commentOptional.get();
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentRepository.save(comment);
        }
    }
}