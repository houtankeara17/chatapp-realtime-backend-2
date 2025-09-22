package com.keara.chatapp_backend.api.controller;

import com.keara.chatapp_backend.api.mapper.AppMapper;
import com.keara.chatapp_backend.api.model.ChatMessage;
import com.keara.chatapp_backend.api.model.User;
import com.keara.chatapp_backend.api.repository.ChatMessageRepository;
import com.keara.chatapp_backend.api.repository.UserRepository;
import com.keara.chatapp_backend.api.dto.MessageDTO;
import com.keara.chatapp_backend.api.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatMessageService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final AppMapper mapper;

    // STOMP endpoint
    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessage payload) {
        payload.setTimestamp(LocalDateTime.now());
        var saved = chatService.save(payload);
        var dto = mapper.toMessageDTO(saved);

        // Broadcast to public topic and personal queues
        messagingTemplate.convertAndSend("/topic/public", dto);
        messagingTemplate.convertAndSend("/queue/messages-" + dto.receiver().id(), dto);
        messagingTemplate.convertAndSend("/queue/messages-" + dto.sender().id(), dto);
    }

    // REST endpoint for history
    @GetMapping("/api/messages/history")
    public List<MessageDTO> history(@RequestParam Long user1, @RequestParam Long user2) {
        return chatService.getChatHistory(user1, user2);
    }
}

