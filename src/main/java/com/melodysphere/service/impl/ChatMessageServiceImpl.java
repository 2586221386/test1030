package com.melodysphere.service.impl;

import com.melodysphere.entity.ChatMessage;
import com.melodysphere.repository.ChatMessageRepository;
import com.melodysphere.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Override
    public ChatMessage sendMessage(Long senderId, Long receiverId, String content) {
        ChatMessage message = new ChatMessage(senderId, receiverId, content);
        return chatMessageRepository.save(message);
    }

    @Override
    public List<ChatMessage> getChatHistory(Long userId1, Long userId2) {
        // 获取两个用户之间的所有聊天记录
        Long[] senderIds = {userId1, userId2};
        Long[] receiverIds = {userId2, userId1};
        return chatMessageRepository.findBySenderIdInAndReceiverIdInOrderBySendTimeAsc(senderIds, receiverIds);
    }

    @Override
    public List<ChatMessage> getUnreadMessages(Long userId) {
        return chatMessageRepository.findByReceiverIdAndReadStatusFalseOrderBySendTimeAsc(userId);
    }

    @Override
    public void markAsRead(Long messageId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setReadStatus(true);
        chatMessageRepository.save(message);
    }

    @Override
    public void markAllAsRead(Long receiverId, Long senderId) {
        List<ChatMessage> messages = chatMessageRepository.findBySenderIdAndReceiverIdOrderBySendTimeAsc(senderId, receiverId);
        messages.forEach(message -> {
            if (!message.isReadStatus()) {
                message.setReadStatus(true);
            }
        });
        chatMessageRepository.saveAll(messages);
    }

    @Override
    public long getUnreadMessageCount(Long userId) {
        return chatMessageRepository.countByReceiverIdAndReadStatusFalse(userId);
    }

    @Override
    public long getUnreadMessageCountFromSender(Long receiverId, Long senderId) {
        return chatMessageRepository.countByReceiverIdAndSenderIdAndReadStatusFalse(receiverId, senderId);
    }

    @Override
    public List<ChatMessage> getUserChatMessages(Long userId) {
        return chatMessageRepository.findBySenderIdOrReceiverIdOrderBySendTimeDesc(userId, userId);
    }
}