package com.melodysphere.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "song")
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String artist;

    private String album;
    
    @Column(nullable = false)
    private String url;
    
    private String cover;
    private String lyric;
    
    private Integer duration;
    private Long size;
    
    @Column(name = "upload_user")
    private Long uploadUser;
    
    @Column(columnDefinition = "TINYINT DEFAULT 1 COMMENT '0待审 1上线 2下架'")
    private Byte status = 1;
    
    @Column(name = "play_count")
    private Long playCount = 0L;
    
    @Column(name = "like_count")
    private Long likeCount = 0L;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // Constructors
    public Song() {}

    public Song(String title, String artist, String url) {
        this.title = title;
        this.artist = artist;
        this.url = url;
        this.createTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getLyric() {
        return lyric;
    }

    public void setLyric(String lyric) {
        this.lyric = lyric;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }

    public Long getUploadUser() {
        return uploadUser;
    }

    public void setUploadUser(Long uploadUser) {
        this.uploadUser = uploadUser;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }

    public Long getPlayCount() {
        return playCount;
    }

    public void setPlayCount(Long playCount) {
        this.playCount = playCount;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    // 用于更新歌曲信息的方法，只在新值不为空时更新
    public void updateFields(String title, String artist, String album, String url, String cover, String lyric) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
        if (artist != null && !artist.trim().isEmpty()) {
            this.artist = artist.trim();
        }
        if (album != null && !album.trim().isEmpty()) {
            this.album = album.trim();
        }
        if (url != null && !url.trim().isEmpty()) {
            this.url = url.trim();
        }
        if (cover != null && !cover.trim().isEmpty()) {
            this.cover = cover.trim();
        }
        if (lyric != null && !lyric.trim().isEmpty()) {
            this.lyric = lyric.trim();
        }
    }
}