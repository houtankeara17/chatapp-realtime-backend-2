package com.keara.chatapp_backend.api.controller;

import com.keara.chatapp_backend.api.dto.MessageDTO;
import com.keara.chatapp_backend.api.mapper.AppMapper;
import com.keara.chatapp_backend.api.model.ChatMessage;
import com.keara.chatapp_backend.api.model.User;
import com.keara.chatapp_backend.api.repository.UserRepository;
import com.keara.chatapp_backend.api.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/messages")
public class ChatController {

    private final ChatMessageService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final AppMapper mapper;
    private final UserRepository userRepository;

    // STOMP endpoint
    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessage payload) {
        payload.setTimestamp(LocalDateTime.now());
        var saved = chatService.save(payload);
        var dto = mapper.toMessageDTO(saved);

        messagingTemplate.convertAndSend("/queue/messages-" + dto.receiver().id(), dto);
        messagingTemplate.convertAndSend("/queue/messages-" + dto.sender().id(), dto);
    }

    // Chat history between two users (secured)
    @GetMapping("/history")
    public List<MessageDTO> history(
            @RequestParam Long userId, // the other user
            Authentication authentication) {

        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return chatService.getChatHistory(currentUser.getId(), userId);
    }

    // Mark messages as read
    @PutMapping("/api/messages/read")
    public void markAsRead(@RequestParam Long senderId, @RequestParam Long receiverId) {
        chatService.markMessagesAsRead(senderId, receiverId);
    }

    // Get unread counts for logged-in user
    @GetMapping("/api/messages/unread/{userId}")
    public Map<Long, Long> unreadCounts(@PathVariable Long userId) {
        return chatService.getUnreadCounts(userId);
    }

}
