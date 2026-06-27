package com.melodysphere.dto;

import java.time.LocalDateTime;

public class JwtResponse {
    private String token;
    private Long id;
    private String username;
    private String email;
    private LocalDateTime expireTime;

    public JwtResponse(String token, Long id, String username, String email, LocalDateTime expireTime) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.expireTime = expireTime;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }
}