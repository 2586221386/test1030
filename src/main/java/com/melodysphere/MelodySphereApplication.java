package com.melodysphere;

import com.melodysphere.entity.Song;
import com.melodysphere.repository.SongRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class MelodySphereApplication implements WebMvcConfigurer {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(MelodySphereApplication.class, args);
        // 初始化一些测试数据
        initTestData(context);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径，确保支持中文文件名
//        registry.addResourceHandler("/songs/**")
//                .addResourceLocations("file:./static/songs/")
//                .setCachePeriod(3600)
//                .resourceChain(true);
//
//        registry.addResourceHandler("/covers/**")
//                .addResourceLocations("file:./static/covers/")
//                .setCachePeriod(3600)
//                .resourceChain(true);
        
//        registry.addResourceHandler("/avatars/**")
//                .addResourceLocations("file:./static/avatars/")
//                .setCachePeriod(3600)
//                .resourceChain(true);
    }

    private static void initTestData(ConfigurableApplicationContext context) {
        SongRepository songRepository = context.getBean(SongRepository.class);
        
        // 检查是否已经有歌曲数据，如果没有则添加一些测试数据
        if (songRepository.count() == 0) {
            Song song1 = new Song();
            song1.setTitle("示例歌曲1");
            song1.setArtist("艺术家1");
            song1.setAlbum("专辑1");
            song1.setUrl("http://example.com/song1.mp3");
            song1.setCover("http://example.com/cover1.jpg");
            song1.setDuration(180);
            song1.setStatus((byte) 1); // 已上线

            Song song2 = new Song();
            song2.setTitle("示例歌曲2");
            song2.setArtist("艺术家2");
            song2.setAlbum("专辑2");
            song2.setUrl("http://example.com/song2.mp3");
            song2.setCover("http://example.com/cover2.jpg");
            song2.setDuration(240);
            song2.setStatus((byte) 1); // 已上线

            Song song3 = new Song();
            song3.setTitle("示例歌曲3");
            song3.setArtist("艺术家3");
            song3.setAlbum("专辑3");
            song3.setUrl("http://example.com/song3.mp3");
            song3.setCover("http://example.com/cover3.jpg");
            song3.setDuration(200);
            song3.setStatus((byte) 1); // 已上线

            songRepository.save(song1);
            songRepository.save(song2);
            songRepository.save(song3);
        }
    }
}