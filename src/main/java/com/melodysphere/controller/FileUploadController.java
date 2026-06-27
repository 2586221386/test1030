package com.melodysphere.controller;

import com.melodysphere.entity.Song;
import com.melodysphere.dto.SongRequest;
import com.melodysphere.service.SongService;
import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 添加Tika相关的导入
import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.ContentHandler;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")
public class FileUploadController {
    
    private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);
    
    @Autowired
    private SongService songService;
    
    @Autowired
    private JwtUtil jwtUtil;

    // 确保目录存在
    private static final String UPLOAD_DIR = "./static/";

    @PostMapping("/song")
    public ResponseEntity<?> uploadSong(
            @RequestParam("title") String title,
            @RequestParam("artist") String artist,
            @RequestParam(value = "album", required = false) String album,
            @RequestParam(value = "lyrics", required = false) String lyrics,
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam(value = "cover", required = false) MultipartFile coverFile,
            HttpServletRequest request) {
        
        logger.info("Received upload request: title={}, artist={}", title, artist);
        logger.info("Audio file: name={}, size={}", audioFile.getOriginalFilename(), audioFile.getSize());
        
        try {
            // 从JWT中获取用户ID
            Long userId = 1L; // 默认值
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                userId = jwtUtil.getUserIdFromToken(token);
            }

            // 创建目录（如果不存在）
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 处理音频文件
            String audioFileName = saveFile(audioFile, "songs");
            if (audioFileName == null) {
                logger.error("Failed to save audio file");
                return ResponseEntity.badRequest().body("音频文件保存失败");
            }
            
            logger.info("Audio file saved as: {}", audioFileName);

            // 处理封面文件（如果提供了）
            String coverFileName = null;
            if (coverFile != null && !coverFile.isEmpty()) {
                logger.info("Cover file: name={}, size={}", coverFile.getOriginalFilename(), coverFile.getSize());
                coverFileName = saveFile(coverFile, "covers");
                logger.info("Cover file saved as: {}", coverFileName);
            } else {
                // 如果没有上传封面文件，使用默认封面
                coverFileName = "test.jpg";
                logger.info("No cover file provided, using default cover: {}", coverFileName);
            }

            // 获取音频时长
            int duration = getAudioDuration(audioFile.getInputStream());

            // 创建歌曲记录
            SongRequest songRequest = new SongRequest();
            songRequest.setTitle(title);
            songRequest.setArtist(artist);
            songRequest.setAlbum(album);
            songRequest.setLyric(lyrics);
            songRequest.setUrl("/songs/" + audioFileName);
            songRequest.setCover("/covers/" + coverFileName);
            songRequest.setDuration(duration); // 设置实际的音频时长
            songRequest.setSize(audioFile.getSize());

            // 保存到数据库
            Song song = songService.createSong(songRequest, userId);
            
            logger.info("Song saved to database with ID: {} and duration: {}", song.getId(), duration);

            return ResponseEntity.ok(song);
        } catch (Exception e) {
            logger.error("Upload failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取音频文件的时长（秒）
     * @param audioInputStream 音频文件输入流
     * @return 时长（秒），如果出错则返回0
     */
    private int getAudioDuration(InputStream audioInputStream) {
        try {
            // 创建临时文件来处理音频流
            Path tempFile = Files.createTempFile("audio_", ".tmp");
            Files.copy(audioInputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
            
            Tika tika = new Tika();
            String mimeType = tika.detect(tempFile.toFile());
            logger.info("Detected MIME type: {}", mimeType);
            
            Parser parser = new AutoDetectParser();
            ContentHandler handler = new BodyContentHandler(-1);
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();
            
            // 使用文件而不是输入流进行解析
            try (InputStream fileInputStream = Files.newInputStream(tempFile)) {
                parser.parse(fileInputStream, handler, metadata, context);
            }
            
            // 删除临时文件
            Files.delete(tempFile);
            
            // 查找时长相关的元数据字段
            String[] durationKeys = {
                "xmpDM:duration",
                "duration",
                "meta:duration",
                "runtime"
            };
            
            for (String key : durationKeys) {
                String durationString = metadata.get(key);
                if (durationString != null) {
                    logger.info("Found duration metadata - key: {}, value: {}", key, durationString);
                    try {
                        // 处理不同的时长格式
                        if (durationString.contains(":")) {
                            // 格式为 "mm:ss" 或 "hh:mm:ss"
                            String[] parts = durationString.split(":");
                            if (parts.length == 2) {
                                // mm:ss
                                int minutes = Integer.parseInt(parts[0]);
                                int seconds = Integer.parseInt(parts[1]);
                                return minutes * 60 + seconds;
                            } else if (parts.length == 3) {
                                // hh:mm:ss
                                int hours = Integer.parseInt(parts[0]);
                                int minutes = Integer.parseInt(parts[1]);
                                int seconds = Integer.parseInt(parts[2]);
                                return hours * 3600 + minutes * 60 + seconds;
                            }
                        } else {
                            // 假设是以秒为单位的数值
                            double durationInSeconds = Double.parseDouble(durationString);
                            return (int) Math.round(durationInSeconds);
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("Failed to parse duration value: {}", durationString);
                    }
                }
            }
            
            // 尝试使用Tika的format-duration字段
            String formatDuration = metadata.get("format-duration");
            if (formatDuration != null) {
                logger.info("Found format-duration metadata: {}", formatDuration);
                // format-duration通常是毫秒单位
                try {
                    long durationMs = Long.parseLong(formatDuration);
                    return (int) (durationMs / 1000);
                } catch (NumberFormatException e) {
                    logger.warn("Failed to parse format-duration value: {}", formatDuration);
                }
            }
            
            // 如果没有找到时长信息，记录所有可用的元数据以便调试
            String[] metadataNames = metadata.names();
            logger.info("Available metadata keys:");
            for (String name : metadataNames) {
                logger.info("  {}: {}", name, metadata.get(name));
            }
            
            return 0; // 如果无法获取时长，则返回0
        } catch (Exception e) {
            logger.error("Failed to get audio duration", e);
            return 0; // 出错时返回0
        }
    }

    private String saveFile(MultipartFile file, String subDir) {
        try {
            // 创建子目录（如果不存在）
            Path subDirPath = Paths.get(UPLOAD_DIR, subDir);
            if (!Files.exists(subDirPath)) {
                Files.createDirectories(subDirPath);
            }

            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // 保存文件
            Path filePath = subDirPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return uniqueFileName;
        } catch (IOException e) {
            logger.error("Failed to save file", e);
            return null;
        }
    }
}