package com.melodysphere.service;

import com.melodysphere.entity.VerificationCode;
import com.melodysphere.repository.VerificationCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class VerificationCodeService {
    
    @Autowired
    private VerificationCodeRepository verificationCodeRepository;
    
    @Autowired
    private EmailService emailService;
    
    /**
     * 生成6位随机数字验证码
     */
    public String generateCode() {
        Random random = new Random();
        int code = random.nextInt(900000) + 100000; // 生成100000-999999之间的随机数
        return String.valueOf(code);
    }
    
    /**
     * 保存验证码并发送邮件
     */
    public VerificationCode saveCode(String email, String code) {
        try {
            // 设置5分钟后过期
            LocalDateTime expireTime = LocalDateTime.now().plusMinutes(5);
            VerificationCode verificationCode = new VerificationCode(email, code, expireTime);
            
            // 保存验证码到数据库
            VerificationCode savedCode = verificationCodeRepository.save(verificationCode);
            
            // 发送验证码邮件
            emailService.sendVerificationCode(email, code);
            
            return savedCode;
        } catch (Exception e) {
            throw new RuntimeException("保存验证码或发送邮件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证验证码是否有效
     */
    public boolean verifyCode(String email, String code) {
        try {
            Optional<VerificationCode> verificationCodeOptional = verificationCodeRepository.findValidCode(email, code);
            return verificationCodeOptional.isPresent();
        } catch (Exception e) {
            throw new RuntimeException("验证验证码时出错: " + e.getMessage(), e);
        }
    }
    
    /**
     * 标记验证码为已使用
     */
    public void markCodeAsUsed(String email, String code) {
        try {
            Optional<VerificationCode> verificationCodeOptional = verificationCodeRepository.findValidCode(email, code);
            if (verificationCodeOptional.isPresent()) {
                VerificationCode verificationCode = verificationCodeOptional.get();
                verificationCode.setStatus((byte) 1); // 标记为已使用
                verificationCodeRepository.save(verificationCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("标记验证码为已使用时出错: " + e.getMessage(), e);
        }
    }
    
    /**
     * 清理过期的验证码
     */
    public void cleanExpiredCodes() {
        // 这里可以实现清理过期验证码的逻辑
        // 为简化实现，暂时不实现
    }
    
    /**
     * 检查邮箱是否已经有有效的验证码
     */
    public boolean hasValidCode(String email) {
        try {
            List<VerificationCode> validCodes = verificationCodeRepository.findValidCodesByEmail(email);
            return !validCodes.isEmpty();
        } catch (Exception e) {
            throw new RuntimeException("检查有效验证码时出错: " + e.getMessage(), e);
        }
    }
}