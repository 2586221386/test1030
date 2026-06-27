package com.melodysphere.service;

import com.melodysphere.entity.Follow;
import com.melodysphere.repository.FollowRepository;
import com.melodysphere.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class FollowService {
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 关注用户
     */
    public Follow followUser(Long userId, Long followUserId) {
        // 检查是否已经关注
        Optional<Follow> existingFollow = followRepository.findByUserIdAndFollowUserId(userId, followUserId);
        if (existingFollow.isPresent()) {
            return existingFollow.get();
        }
        
        // 创建关注关系
        Follow follow = new Follow(userId, followUserId);
        return followRepository.save(follow);
    }
    
    /**
     * 取消关注
     */
    public void unfollowUser(Long userId, Long followUserId) {
        followRepository.deleteByUserIdAndFollowUserId(userId, followUserId);
    }
    
    /**
     * 检查是否已关注
     */
    public boolean isFollowing(Long userId, Long followUserId) {
        return followRepository.findByUserIdAndFollowUserId(userId, followUserId).isPresent();
    }
    
    /**
     * 获取用户的关注列表
     */
    public List<Follow> getFollowing(Long userId) {
        return followRepository.findByUserId(userId);
    }
    
    /**
     * 获取用户的粉丝列表
     */
    public List<Follow> getFollowers(Long userId) {
        return followRepository.findByFollowUserId(userId);
    }
    
    /**
     * 获取关注数量
     */
    public long getFollowingCount(Long userId) {
        return followRepository.findByUserId(userId).size();
    }
    
    /**
     * 获取粉丝数量
     */
    public long getFollowerCount(Long userId) {
        return followRepository.findByFollowUserId(userId).size();
    }
}