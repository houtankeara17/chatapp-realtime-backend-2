package com.keara.chatapp_backend.api.dto;

import java.time.LocalDateTime;

public record MessageDTO(Long id, String content, LocalDateTime timestamp, UserDTO sender, UserDTO receiver) {}