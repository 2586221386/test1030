package com.melodysphere.dto;

import com.melodysphere.entity.Playlist;

import java.time.LocalDateTime;

public class PlaylistWithSongCountDTO {
    private Long id;
    private String name;
    private String description;
    private String cover;
    private Long creatorId;
    private Boolean isPublic;
    private LocalDateTime createTime;
    private int songCount;

    // 从Playlist实体创建DTO
    public static PlaylistWithSongCountDTO fromPlaylist(Playlist playlist, int songCount) {
        PlaylistWithSongCountDTO dto = new PlaylistWithSongCountDTO();
        dto.setId(playlist.getId());
        dto.setName(playlist.getName());
        dto.setDescription(playlist.getDescription());
        dto.setCover(playlist.getCover());
        dto.setCreatorId(playlist.getCreatorId());
        // 确保正确处理isPublic字段
        Boolean isPublic = playlist.getPublic();
        if (isPublic == null) {
            // 如果数据库中is_public字段为null，则默认为公开(true)
            dto.setPublic(true);
        } else {
            // 确保isPublic是标准的布尔值
            dto.setPublic(Boolean.TRUE.equals(isPublic));
        }
        dto.setCreateTime(playlist.getCreateTime());
        dto.setSongCount(songCount);
        return dto;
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

    public int getSongCount() {
        return songCount;
    }

    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
}