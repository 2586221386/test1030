package com.melodysphere.repository;

import com.melodysphere.entity.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    List<Follow> findByUserId(Long userId);
    List<Follow> findByFollowUserId(Long followUserId);
    Optional<Follow> findByUserIdAndFollowUserId(Long userId, Long followUserId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Follow f WHERE f.userId = :userId AND f.followUserId = :followUserId")
    void deleteByUserIdAndFollowUserId(Long userId, Long followUserId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Follow f WHERE f.userId = :userId OR f.followUserId = :followUserId")
    void deleteByUserIdOrFollowUserId(Long userId, Long followUserId);
}