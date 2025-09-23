package com.keara.chatapp_backend.api.dto;

public record ChatMessageRequest(Long senderId, Long receiverId, String content) {}
