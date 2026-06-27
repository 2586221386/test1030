package com.melodysphere.controller;

import com.melodysphere.service.VerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/verification")
@CrossOrigin(origins = "*")
public class VerificationController {
    
    @Autowired
    private VerificationCodeService verificationCodeService;
    
    /**
     * 发送验证码到指定邮箱
     */
    @PostMapping("/send-code")
    public ResponseEntity<?> sendVerificationCode(@RequestParam String email) {
        try {
            // 检查参数
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest().body("邮箱地址不能为空");
            }
            
            // 检查邮箱格式
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return ResponseEntity.badRequest().body("邮箱地址格式不正确");
            }
            
            // 检查是否已经有有效的验证码
            if (verificationCodeService.hasValidCode(email)) {
                return ResponseEntity.badRequest().body("验证码已发送，请查看邮箱（如未收到请检查垃圾箱或等待5分钟后重试）");
            }
            
            // 生成验证码
            String code = verificationCodeService.generateCode();
            
            // 保存验证码并发送邮件
            verificationCodeService.saveCode(email, code);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "验证码已发送至您的邮箱，请查收");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            e.printStackTrace(); // 打印错误堆栈
            return ResponseEntity.status(500).body("发送验证码失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); // 打印错误堆栈
            return ResponseEntity.status(500).body("发送验证码失败：系统错误");
        }
    }
    
    /**
     * 验证邮箱验证码
     */
    @PostMapping("/verify-code")
    public ResponseEntity<?> verifyCode(@RequestParam String email, @RequestParam String code) {
        try {
            // 检查参数
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest().body("邮箱地址不能为空");
            }
            
            if (code == null || code.isEmpty()) {
                return ResponseEntity.badRequest().body("验证码不能为空");
            }
            
            boolean isValid = verificationCodeService.verifyCode(email, code);
            
            if (isValid) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "验证码验证成功");
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body("验证码无效或已过期");
            }
        } catch (RuntimeException e) {
            e.printStackTrace(); // 打印错误堆栈
            return ResponseEntity.status(500).body("验证验证码时出错：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); // 打印错误堆栈
            return ResponseEntity.status(500).body("验证验证码时出错：系统错误");
        }
    }
}