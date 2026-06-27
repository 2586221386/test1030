package com.melodysphere.controller;

import com.melodysphere.dto.LoginRequest;
import com.melodysphere.dto.RegisterRequest;
import com.melodysphere.dto.JwtResponse;
import com.melodysphere.entity.User;
import com.melodysphere.service.AuthService;
import com.melodysphere.service.UserService;
import com.melodysphere.service.VerificationCodeService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private VerificationCodeService verificationCodeService;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (userService.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().body("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userService.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.badRequest().body("邮箱已被使用");
        }
        
        // 验证邮箱验证码
        if (!verificationCodeService.verifyCode(registerRequest.getEmail(), registerRequest.getVerificationCode())) {
            return ResponseEntity.badRequest().body("验证码无效或已过期");
        }
        
        // 创建用户
        User user = userService.registerUser(registerRequest);
        
        // 标记验证码为已使用
        verificationCodeService.markCodeAsUsed(registerRequest.getEmail(), registerRequest.getVerificationCode());
        
        return ResponseEntity.ok("用户注册成功");
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        
        if (jwtResponse != null) {
            return ResponseEntity.ok(jwtResponse);
        } else {
            return ResponseEntity.badRequest().body("用户名或密码错误");
        }
    }
}