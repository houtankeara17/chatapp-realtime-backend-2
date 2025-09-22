package com.keara.chatapp_backend.api.dto;

public record RegisterRequest(String username, String password, String nickname, String avatar) {}