package com.keara.chatapp_backend.api.service.impl;

import com.keara.chatapp_backend.api.dto.MessageDTO;
import com.keara.chatapp_backend.api.mapper.AppMapper;
import com.keara.chatapp_backend.api.model.ChatMessage;
import com.keara.chatapp_backend.api.repository.ChatMessageRepository;
import com.keara.chatapp_backend.api.repository.UserRepository;
import com.keara.chatapp_backend.api.service.ChatMessageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatMessageRepository chatRepo;
    private final UserRepository userRepo;
    private final AppMapper mapper;

    @Override
    public ChatMessage save(ChatMessage message) {
        var sender = userRepo.findById(message.getSender().getId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        var receiver = userRepo.findById(message.getReceiver().getId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        message.setSender(sender);
        message.setReceiver(receiver);
        message.setRead(false); // new messages are unread

        return chatRepo.save(message);
    }

    @Override
    public List<MessageDTO> getChatHistory(Long user1Id, Long user2Id) {
        var list = chatRepo.findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByTimestampAsc(
                user1Id, user2Id, user1Id, user2Id);
        return list.stream()
                .map(mapper::toMessageDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markMessagesAsRead(Long senderId, Long receiverId) {
        chatRepo.markAsRead(senderId, receiverId);
    }

    @Override
    public Map<Long, Long> getUnreadCounts(Long receiverId) {
        List<Object[]> rows = chatRepo.countUnreadByReceiver(receiverId);
        Map<Long, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put((Long) row[0], (Long) row[1]); // senderId → count
        }
        return result;
    }
}
