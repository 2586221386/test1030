package com.melodysphere.entity;

import javax.persistence.*;
import javax.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "playlist")
public class Playlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;
    private String cover;

    @Column(name = "creator_id")
    private Long creatorId;

    @Column(name = "is_public")
    private Boolean isPublic = true;
    
    // 添加一个方法来处理数据库中可能的数字类型值
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    // 处理可能从数据库获取的数字类型值
    public void setIsPublic(Integer isPublic) {
        if (isPublic != null) {
            this.isPublic = isPublic == 1;
        }
    }
    
    // 处理可能从数据库获取的字符串类型值
    public void setIsPublic(String isPublic) {
        if (isPublic != null) {
            this.isPublic = "1".equals(isPublic) || "true".equalsIgnoreCase(isPublic);
        }
    }

    @Column(name = "create_time")
    private LocalDateTime createTime;

    // Constructors
    public Playlist() {}

    public Playlist(String name, Long creatorId) {
        this.name = name;
        this.creatorId = creatorId;
        this.createTime = LocalDateTime.now();
        // 默认设置为公开
        this.isPublic = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Boolean getPublic() {
        return isPublic;
    }

    public void setPublic(Boolean aPublic) {
        isPublic = aPublic;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}