package com.melodysphere.config;

import com.melodysphere.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers("/api/auth/**").permitAll()
            .antMatchers("/api/users/**").permitAll()  // 允许访问用户接口
            .antMatchers("/api/songs/**").permitAll()
            .antMatchers("/api/recommendations/**").permitAll()
            .antMatchers("/api/upload/**").permitAll() // 允许文件上传
            .antMatchers("/api/admin/**").permitAll() // 允许访问管理员接口
            .antMatchers("/api/search/**").permitAll() // 允许访问搜索接口
            .antMatchers("/api/playlists/**").permitAll() // 允许访问歌单接口
            .antMatchers("/api/favorites/**").permitAll() // 允许访问收藏的歌曲接口
            .antMatchers("/api/playlist-favorites/**").permitAll() // 允许访问收藏的歌单接口
            .antMatchers("/api/history/**").permitAll() // 允许访问播放历史接口
            .antMatchers("/api/comments/**").permitAll() // 允许访问评论接口
            .antMatchers("/api/follow/**").permitAll() // 允许访问关注接口
            .antMatchers("/api/chat/**").permitAll() // 允许访问聊天接口
            .antMatchers("/api/verification/**").permitAll() // 允许访问验证码接口
            .antMatchers("/songs/**").permitAll()  // 允许访问歌曲文件
            .antMatchers("/covers/**").permitAll()  // 允许访问封面文件
            .antMatchers("/avatars/**").permitAll()// 允许访问头像文件
            .antMatchers("/static/**").permitAll() // 允许访问静态资源
            .anyRequest().authenticated();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}