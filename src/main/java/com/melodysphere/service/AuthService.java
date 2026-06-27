package com.melodysphere.service;

import com.melodysphere.entity.User;
import com.melodysphere.dto.LoginRequest;
import com.melodysphere.dto.JwtResponse;
import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Optional<User> userOptional = userService.findByUsername(loginRequest.getUsername());
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                // 更新最后登录时间
                user.setLastLogin(LocalDateTime.now());
                userService.updateUser(user);
                
                // 生成JWT令牌
                String token = jwtUtil.generateToken(user.getId(), user.getUsername());
                LocalDateTime expireTime = LocalDateTime.now().plusSeconds(86400); // 24小时过期
                
                return new JwtResponse(token, user.getId(), user.getUsername(), user.getEmail(), expireTime);
            }
        }
        
        return null;
    }
}