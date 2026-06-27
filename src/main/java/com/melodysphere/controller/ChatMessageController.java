package com.melodysphere.controller;

import com.melodysphere.entity.ChatMessage;
import com.melodysphere.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatMessageController {

    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 发送消息
     */
    @PostMapping("/send")
    public ResponseEntity<ChatMessage> sendMessage(
            @RequestParam Long senderId,
            @RequestParam Long receiverId,
            @RequestParam String content) {
        ChatMessage message = chatMessageService.sendMessage(senderId, receiverId, content);
        return ResponseEntity.ok(message);
    }

    /**
     * 获取聊天记录
     */
    @GetMapping("/history")
    public ResponseEntity<List<ChatMessage>> getChatHistory(
            @RequestParam Long userId1,
            @RequestParam Long userId2) {
        List<ChatMessage> history = chatMessageService.getChatHistory(userId1, userId2);
        return ResponseEntity.ok(history);
    }

    /**
     * 获取未读消息
     */
    @GetMapping("/unread")
    public ResponseEntity<List<ChatMessage>> getUnreadMessages(@RequestParam Long userId) {
        List<ChatMessage> unreadMessages = chatMessageService.getUnreadMessages(userId);
        return ResponseEntity.ok(unreadMessages);
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/read/{messageId}")
    public ResponseEntity<Void> markAsRead(@PathVariable Long messageId) {
        chatMessageService.markAsRead(messageId);
        return ResponseEntity.ok().build();
    }

    /**
     * 标记所有来自特定发送者的消息为已读
     */
    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @RequestParam Long receiverId,
            @RequestParam Long senderId) {
        chatMessageService.markAllAsRead(receiverId, senderId);
        return ResponseEntity.ok().build();
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadMessageCount(@RequestParam Long userId) {
        long count = chatMessageService.getUnreadMessageCount(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * 获取来自特定发送者的未读消息数量
     */
    @GetMapping("/unread-count-from")
    public ResponseEntity<Long> getUnreadMessageCountFromSender(
            @RequestParam Long receiverId,
            @RequestParam Long senderId) {
        long count = chatMessageService.getUnreadMessageCountFromSender(receiverId, senderId);
        return ResponseEntity.ok(count);
    }

    /**
     * 获取用户参与的所有聊天消息
     */
    @GetMapping("/user-messages")
    public ResponseEntity<List<ChatMessage>> getUserChatMessages(@RequestParam Long userId) {
        List<ChatMessage> messages = chatMessageService.getUserChatMessages(userId);
        return ResponseEntity.ok(messages);
    }
}