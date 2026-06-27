package com.melodysphere.repository;

import com.melodysphere.entity.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {
    
    /**
     * 根据邮箱和验证码查找有效的验证码（未过期且未使用的）
     */
    @Query("SELECT v FROM VerificationCode v WHERE v.email = :email AND v.code = :code AND v.expireTime > CURRENT_TIMESTAMP AND v.status = 0")
    Optional<VerificationCode> findValidCode(@Param("email") String email, @Param("code") String code);
    
    /**
     * 根据邮箱查找该邮箱最近的验证码
     */
    List<VerificationCode> findTop5ByEmailOrderByCreateTimeDesc(String email);
    
    /**
     * 根据邮箱查找有效的验证码
     */
    @Query("SELECT v FROM VerificationCode v WHERE v.email = :email AND v.expireTime > CURRENT_TIMESTAMP AND v.status = 0 ORDER BY v.createTime DESC")
    List<VerificationCode> findValidCodesByEmail(@Param("email") String email);
}