package com.melodysphere.util;

import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.ContentHandler;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * 工具类用于提取音频文件的时长信息
 */
public class AudioDurationExtractor {
    
    private static final Logger logger = LoggerFactory.getLogger(AudioDurationExtractor.class);
    
    /**
     * 从音频文件中提取时长（秒）
     * @param audioFile 音频文件
     * @return 时长（秒），如果出错则返回0
     */
    public static int extractDuration(File audioFile) {
        try (InputStream inputStream = new FileInputStream(audioFile)) {
            return extractDuration(inputStream);
        } catch (Exception e) {
            logger.error("Failed to extract duration from file: " + audioFile.getAbsolutePath(), e);
            return 0;
        }
    }
    
    /**
     * 从音频输入流中提取时长（秒）
     * @param audioInputStream 音频输入流
     * @return 时长（秒），如果出错则返回0
     */
    public static int extractDuration(InputStream audioInputStream) {
        try {
            AutoDetectParser parser = new AutoDetectParser();
            ContentHandler handler = new BodyContentHandler(-1);
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();
            
            parser.parse(audioInputStream, handler, metadata, context);
            
            // 查找时长相关的元数据字段
            String[] durationKeys = {
                "xmpDM:duration",
                "duration",
                "meta:duration",
                "runtime",
                "format-duration"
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
                            // 处理数字格式的时长
                            if (key.equals("format-duration")) {
                                // format-duration通常是微秒单位
                                long durationMicros = Long.parseLong(durationString);
                                return (int) (durationMicros / 1000000);
                            } else {
                                // 假设是以秒为单位的数值
                                double durationInSeconds = Double.parseDouble(durationString);
                                return (int) Math.round(durationInSeconds);
                            }
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("Failed to parse duration value: {}", durationString);
                    }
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
            logger.error("Failed to extract duration from input stream", e);
            return 0; // 出错时返回0
        }
    }
}