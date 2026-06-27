package com.melodysphere.controller;

import com.melodysphere.entity.User;
import com.melodysphere.dto.UserResponse;
import com.melodysphere.service.UserService;
import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> userOptional = userService.findById(id);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            UserResponse userResponse = new UserResponse();
            userResponse.setId(user.getId());
            userResponse.setUsername(user.getUsername());
            userResponse.setEmail(user.getEmail());
            userResponse.setPhone(user.getPhone());
            userResponse.setAvatar(user.getAvatar());
            userResponse.setBio(user.getBio());
            userResponse.setCreateTime(user.getCreateTime());
            userResponse.setLastLogin(user.getLastLogin());
            userResponse.setStatus(user.getStatus());
            
            return ResponseEntity.ok(userResponse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        Optional<User> userOptional = userService.findById(id);
        if (userOptional.isPresent()) {
            User existingUser = userOptional.get();
            // 更新用户信息
            existingUser.setUsername(user.getUsername());
            existingUser.setEmail(user.getEmail());
            existingUser.setPhone(user.getPhone());
            existingUser.setAvatar(user.getAvatar());
            existingUser.setBio(user.getBio());
            
            User updatedUser = userService.updateUser(existingUser);
            
            UserResponse userResponse = new UserResponse();
            userResponse.setId(updatedUser.getId());
            userResponse.setUsername(updatedUser.getUsername());
            userResponse.setEmail(updatedUser.getEmail());
            userResponse.setPhone(updatedUser.getPhone());
            userResponse.setAvatar(updatedUser.getAvatar());
            userResponse.setBio(updatedUser.getBio());
            userResponse.setCreateTime(updatedUser.getCreateTime());
            userResponse.setLastLogin(updatedUser.getLastLogin());
            userResponse.setStatus(updatedUser.getStatus());
            
            return ResponseEntity.ok(userResponse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // 确保目录存在
    private static final String AVATAR_UPLOAD_DIR = "./static/avatars/";
    
    @PostMapping("/{id}/avatar")
    public ResponseEntity<?> updateAvatar(
            @PathVariable Long id,
            @RequestParam("avatar") MultipartFile avatarFile,
            HttpServletRequest request) {
        
        try {
            // 从JWT token中获取用户ID
            String token = request.getHeader("Authorization");
            Long tokenUserId = null;
            
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                if (jwtUtil.validateToken(token)) {
                    tokenUserId = jwtUtil.getUserIdFromToken(token);
                    System.out.println("Token中的用户ID: " + tokenUserId);
                    System.out.println("路径中的用户ID: " + id);
                    
                    // 验证用户只能更新自己的头像
                    if (!tokenUserId.equals(id)) {
                        return ResponseEntity.status(403).body("无权限更新其他用户的头像");
                    }
                }
            }
            
            // 如果无法从token获取用户ID，则拒绝请求
            if (tokenUserId == null) {
                return ResponseEntity.status(401).body("未授权访问");
            }
            
            // 检查用户是否存在
            Optional<User> userOptional = userService.findById(id);
            if (!userOptional.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOptional.get();
            
            // 创建目录（如果不存在）
            File uploadDir = new File(AVATAR_UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 生成唯一文件名
            String originalFileName = avatarFile.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String uniqueFileName = "avatar_" + id + "_" + UUID.randomUUID().toString() + fileExtension;
            
            // 保存文件
            Path filePath = Paths.get(AVATAR_UPLOAD_DIR, uniqueFileName);
            Files.copy(avatarFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // 更新用户头像路径
            String avatarUrl = "/avatars/" + uniqueFileName;
            user.setAvatar(avatarUrl);
            User updatedUser = userService.updateUser(user);
            
            // 构建响应
            UserResponse userResponse = new UserResponse();
            userResponse.setId(updatedUser.getId());
            userResponse.setUsername(updatedUser.getUsername());
            userResponse.setEmail(updatedUser.getEmail());
            userResponse.setPhone(updatedUser.getPhone());
            userResponse.setAvatar(updatedUser.getAvatar());
            userResponse.setBio(updatedUser.getBio());
            userResponse.setCreateTime(updatedUser.getCreateTime());
            userResponse.setLastLogin(updatedUser.getLastLogin());
            userResponse.setStatus(updatedUser.getStatus());
            
            return ResponseEntity.ok(userResponse);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("上传头像失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("更新头像失败: " + e.getMessage());
        }
    }
    
    // 这里可以添加更多用户相关的方法
}