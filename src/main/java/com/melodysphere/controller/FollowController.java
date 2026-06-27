package com.melodysphere.controller;

import com.melodysphere.entity.Follow;
import com.melodysphere.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/follow")
@CrossOrigin(origins = "*")
public class FollowController {
    
    @Autowired
    private FollowService followService;
    
    @PostMapping
    public ResponseEntity<Follow> followUser(
            @RequestParam Long userId,
            @RequestParam Long followUserId) {
        Follow follow = followService.followUser(userId, followUserId);
        return ResponseEntity.ok(follow);
    }
    
    @DeleteMapping
    public ResponseEntity<Void> unfollowUser(
            @RequestParam Long userId,
            @RequestParam Long followUserId) {
        followService.unfollowUser(userId, followUserId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/check")
    public ResponseEntity<Boolean> isFollowing(
            @RequestParam Long userId,
            @RequestParam Long followUserId) {
        boolean isFollowing = followService.isFollowing(userId, followUserId);
        return ResponseEntity.ok(isFollowing);
    }
    
    @GetMapping("/followers/count")
    public ResponseEntity<Long> getFollowerCount(@RequestParam Long userId) {
        long count = followService.getFollowerCount(userId);
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/following/count")
    public ResponseEntity<Long> getFollowingCount(@RequestParam Long userId) {
        long count = followService.getFollowingCount(userId);
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/following")
    public ResponseEntity<List<Follow>> getFollowing(@RequestParam Long userId) {
        List<Follow> following = followService.getFollowing(userId);
        return ResponseEntity.ok(following);
    }
    
    @GetMapping("/followers")
    public ResponseEntity<List<Follow>> getFollowers(@RequestParam Long userId) {
        List<Follow> followers = followService.getFollowers(userId);
        return ResponseEntity.ok(followers);
    }
}