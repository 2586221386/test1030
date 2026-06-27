package com.melodysphere.service;

import com.melodysphere.entity.Song;
import com.melodysphere.repository.SongRepository;
import com.melodysphere.dto.SongRequest;
import com.melodysphere.dto.SongResponse;
import com.melodysphere.entity.History;
import com.melodysphere.repository.HistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SongService {
    
    @Autowired
    private SongRepository songRepository;
    
    @Autowired
    private HistoryRepository historyRepository;
    
    // 文件存储路径
    private static final String UPLOAD_DIR = "./static/";
    
    public Page<Song> getAllSongs(Pageable pageable) {
        return songRepository.findByStatus((byte) 1, pageable); // 只返回已上线的歌曲
    }
    
    public Optional<Song> getSongById(Long id) {
        return songRepository.findById(id);
    }
    
    public List<Song> getSongsByAlbum(String albumName) {
        return songRepository.findByAlbumContainingIgnoreCase(albumName, PageRequest.of(0, 100)).getContent();
    }
    
    public List<Song> getSongsByArtist(String artistName) {
        return songRepository.findByArtistContainingIgnoreCase(artistName, PageRequest.of(0, 100)).getContent();
    }
    
    public List<Song> getSongsByUploader(Long uploaderId) {
        return songRepository.findByUploadUser(uploaderId);
    }
    
    public Song createSong(SongRequest songRequest, Long uploadUserId) {
        Song song = new Song();
        song.setTitle(songRequest.getTitle());
        song.setArtist(songRequest.getArtist());
        song.setAlbum(songRequest.getAlbum());
        song.setUrl(songRequest.getUrl());
        song.setCover(songRequest.getCover());
        song.setLyric(songRequest.getLyric());
        song.setDuration(songRequest.getDuration());
        song.setSize(songRequest.getSize());
        song.setUploadUser(uploadUserId);
        song.setStatus((byte) 0); // 默认为待审核状态
        song.setCreateTime(LocalDateTime.now()); // 设置创建时间
        
        return songRepository.save(song);
    }
    
    public Song updateSong(Long id, SongRequest songRequest) {
        Optional<Song> songOptional = songRepository.findById(id);
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            song.setTitle(songRequest.getTitle());
            song.setArtist(songRequest.getArtist());
            song.setAlbum(songRequest.getAlbum());
            song.setUrl(songRequest.getUrl());
            song.setCover(songRequest.getCover());
            song.setLyric(songRequest.getLyric());
            song.setDuration(songRequest.getDuration());
            song.setSize(songRequest.getSize());
            
            return songRepository.save(song);
        }
        return null;
    }
    
    public Song updateSongWithFiles(Long id, SongRequest songRequest, MultipartFile songFile, MultipartFile coverFile, Long userId) {
        Optional<Song> songOptional = songRepository.findById(id);
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            
            // 更新文本字段（仅当不为空时）
            song.updateFields(
                songRequest.getTitle(),
                songRequest.getArtist(),
                songRequest.getAlbum(),
                null, // URL will be updated if file is uploaded
                null, // Cover will be updated if file is uploaded
                songRequest.getLyric()
            );
            
            // 处理歌曲文件上传
            if (songFile != null && !songFile.isEmpty()) {
                try {
                    String fileName = saveFile(songFile, "songs");
                    song.setUrl("/songs/" + fileName);
                    // 更新文件大小
                    song.setSize(songFile.getSize());
                } catch (IOException e) {
                    e.printStackTrace();
                    // 文件上传失败，但不影响其他字段的更新
                }
            }
            
            // 处理封面文件上传
            if (coverFile != null && !coverFile.isEmpty()) {
                try {
                    String fileName = saveFile(coverFile, "covers");
                    song.setCover("/covers/" + fileName);
                } catch (IOException e) {
                    e.printStackTrace();
                    // 文件上传失败，但不影响其他字段的更新
                }
            }
            
            return songRepository.save(song);
        }
        return null;
    }
    
    private String saveFile(MultipartFile file, String subDir) throws IOException {
        // 确保目录存在
        Path uploadPath = Paths.get(UPLOAD_DIR + subDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // 生成唯一文件名
        String originalFileName = file.getOriginalFilename();
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString() + extension;
        
        // 保存文件
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);
        
        return fileName;
    }
    
    public void deleteSong(Long id) {
        songRepository.deleteById(id);
    }
    
    public Page<Song> searchSongs(String keyword, Pageable pageable) {
        return songRepository.findByTitleContainingIgnoreCase(keyword, pageable);
    }
    
    public Page<Song> searchAllFields(String keyword, Pageable pageable) {
        return songRepository.findByKeywordInTitleArtistAlbumOrLyric(keyword, pageable);
    }
    
    public void incrementPlayCount(Long id) {
        Optional<Song> songOptional = songRepository.findById(id);
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            song.setPlayCount(song.getPlayCount() + 1);
            songRepository.save(song);
        }
    }
    
    public void likeSong(Long id) {
        Optional<Song> songOptional = songRepository.findById(id);
        if (songOptional.isPresent()) {
            Song song = songOptional.get();
            song.setLikeCount(song.getLikeCount() + 1);
            songRepository.save(song);
        }
    }
    
    public void playSong(Long userId, Long songId) {
        // 增加播放次数
        incrementPlayCount(songId);
        
        // 记录播放历史
        History history = new History(userId, songId);
        historyRepository.save(history);
    }
    
    /**
     * 获取播放量最高的歌曲
     * @param limit 返回歌曲数量
     * @return 播放量最高的歌曲列表
     */
    public List<Song> getTopPlayedSongs(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return songRepository.findAllByOrderByPlayCountDesc(pageable).getContent();
    }
    
    /**
     * 获取点赞数最高的歌曲
     * @param limit 返回歌曲数量
     * @return 点赞数最高的歌曲列表
     */
    public List<Song> getTopLikedSongs(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return songRepository.findAllByOrderByLikeCountDesc(pageable).getContent();
    }
}