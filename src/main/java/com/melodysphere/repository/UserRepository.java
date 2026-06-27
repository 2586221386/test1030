package com.melodysphere.repository;

import com.melodysphere.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
    
    // 新增的查询方法
    Page<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
        String username, String email, String phone, Pageable pageable);
    
    Page<User> findByStatus(Byte status, Pageable pageable);
    
    Page<User> findByCreateTimeAfter(LocalDateTime dateTime, Pageable pageable);
    
    // 获取用户增长趋势数据
    @Query("SELECT DATE(u.createTime) as date, COUNT(u) as count FROM User u " +
           "WHERE u.createTime >= :startDate AND u.createTime <= :endDate " +
           "GROUP BY DATE(u.createTime) " +
           "ORDER BY date")
    java.util.List<Object[]> findUserGrowthData(@Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
    
    // 统计指定时间之后创建的用户数量
    long countByCreateTimeAfter(LocalDateTime dateTime);
}