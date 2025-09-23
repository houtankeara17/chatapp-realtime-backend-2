package com.keara.chatapp_backend.api.service;

import com.keara.chatapp_backend.api.dto.MessageDTO;
import com.keara.chatapp_backend.api.model.ChatMessage;

import java.util.List;
import java.util.Map;

public interface ChatMessageService {
    ChatMessage save(ChatMessage message);
    List<MessageDTO> getChatHistory(Long user1Id, Long user2Id);

    void markMessagesAsRead(Long senderId, Long receiverId);
    Map<Long, Long> getUnreadCounts(Long receiverId);
}
