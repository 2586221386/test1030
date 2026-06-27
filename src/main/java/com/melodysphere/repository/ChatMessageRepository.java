package com.melodysphere.repository;

import com.melodysphere.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // 根据发送者和接收者获取聊天记录
    List<ChatMessage> findBySenderIdAndReceiverIdOrderBySendTimeAsc(Long senderId, Long receiverId);
    
    // 根据接收者获取未读消息
    List<ChatMessage> findByReceiverIdAndReadStatusFalseOrderBySendTimeAsc(Long receiverId);
    
    // 根据接收者和发送者获取未读消息数量
    long countByReceiverIdAndSenderIdAndReadStatusFalse(Long receiverId, Long senderId);
    
    // 根据接收者获取未读消息总数
    long countByReceiverIdAndReadStatusFalse(Long receiverId);
    
    // 获取两个用户之间的所有聊天记录
    List<ChatMessage> findBySenderIdInAndReceiverIdInOrderBySendTimeAsc(Long[] senderIds, Long[] receiverIds);
    
    // 获取用户参与的所有消息（作为发送者或接收者）
    List<ChatMessage> findBySenderIdOrReceiverIdOrderBySendTimeDesc(Long senderId, Long receiverId);
}