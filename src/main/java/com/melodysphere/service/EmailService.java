package com.melodysphere.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    /**
     * 发送验证码邮件
     * @param to 收件人邮箱
     * @param code 验证码
     */
    public void sendVerificationCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("MelodySphere 邮箱验证码");
        message.setText(
            "您好！\n\n" +
            "感谢您注册 MelodySphere 音乐平台。\n" +
            "您的邮箱验证码是：" + code + "\n\n" +
            "验证码有效期为5分钟，请尽快完成注册。\n\n" +
            "如果您没有进行注册操作，请忽略此邮件。\n\n" +
            "祝您使用愉快！\n" +
            "MelodySphere 团队"
        );
        
        mailSender.send(message);
    }
}