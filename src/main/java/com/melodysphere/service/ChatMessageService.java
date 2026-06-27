package com.melodysphere.service;

import com.melodysphere.entity.ChatMessage;
import java.util.List;

public interface ChatMessageService {
    // 发送消息
    ChatMessage sendMessage(Long senderId, Long receiverId, String content);
    
    // 获取两个用户之间的聊天记录
    List<ChatMessage> getChatHistory(Long userId1, Long userId2);
    
    // 获取用户的未读消息
    List<ChatMessage> getUnreadMessages(Long userId);
    
    // 标记消息为已读
    void markAsRead(Long messageId);
    
    // 标记所有来自特定发送者的消息为已读
    void markAllAsRead(Long receiverId, Long senderId);
    
    // 获取未读消息数量
    long getUnreadMessageCount(Long userId);
    
    // 获取来自特定发送者的未读消息数量
    long getUnreadMessageCountFromSender(Long receiverId, Long senderId);
    
    // 获取用户参与的所有聊天消息
    List<ChatMessage> getUserChatMessages(Long userId);
}