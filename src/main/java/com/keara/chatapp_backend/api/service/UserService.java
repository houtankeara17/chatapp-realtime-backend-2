package com.keara.chatapp_backend.api.service;

import com.keara.chatapp_backend.api.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User register(User user);
    Optional<User> findByUsername(String username);
    Optional<User> findById(Long id);
    List<User> findAll();
}
