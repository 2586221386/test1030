package com.melodysphere.controller;

import com.melodysphere.entity.Comment;
import com.melodysphere.dto.CommentRequest;
import com.melodysphere.dto.CommentResponse;
import com.melodysphere.service.CommentService;
import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/song/{songId}")
    public ResponseEntity<Page<CommentResponse>> getCommentsBySongId(
            @PathVariable Long songId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentResponse> comments = commentService.getCommentsBySongId(songId, pageable);
        return ResponseEntity.ok(comments);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Comment>> getCommentsByUserId(@PathVariable Long userId) {
        List<Comment> comments = commentService.getCommentsByUserId(userId);
        return ResponseEntity.ok(comments);
    }
    
    @PostMapping
    public ResponseEntity<Comment> createComment(
            @RequestBody CommentRequest commentRequest,
            HttpServletRequest request) {
        // 从JWT中获取用户ID
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            Comment comment = commentService.createComment(commentRequest, userId);
            return ResponseEntity.ok(comment);
        }
        return ResponseEntity.badRequest().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<Void> likeComment(@PathVariable Long id) {
        commentService.likeComment(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/song/{songId}/replies/{parentId}")
    public ResponseEntity<List<CommentResponse>> getRepliesByCommentId(
            @PathVariable Long songId,
            @PathVariable Long parentId) {
        List<CommentResponse> replies = commentService.getRepliesByCommentId(songId, parentId);
        return ResponseEntity.ok(replies);
    }
}