package com.keara.chatapp_backend.api.service.impl;

import com.keara.chatapp_backend.api.dto.MessageDTO;
import com.keara.chatapp_backend.api.mapper.AppMapper;
import com.keara.chatapp_backend.api.model.ChatMessage;
import com.keara.chatapp_backend.api.repository.ChatMessageRepository;
import com.keara.chatapp_backend.api.repository.UserRepository;
import com.keara.chatapp_backend.api.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatMessageRepository chatRepo;
    private final UserRepository userRepo;
    private final AppMapper mapper;

    @Override
    public ChatMessage save(ChatMessage message) {
        // Ensure sender/receiver are managed entities
        var sender = userRepo.findById(message.getSender().getId()).orElseThrow();
        var receiver = userRepo.findById(message.getReceiver().getId()).orElseThrow();
        message.setSender(sender);
        message.setReceiver(receiver);
        return chatRepo.save(message);
    }

    @Override
    public List<MessageDTO> getChatHistory(Long user1Id, Long user2Id) {
        var list = chatRepo.findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByTimestampAsc(
                user1Id, user2Id, user1Id, user2Id);
        return list.stream().map(mapper::toMessageDTO).collect(Collectors.toList());
    }
}