package com.keara.chatapp_backend.api.dto;

public record LoginResponse(String token, String username, String nickname, String avatar) {}