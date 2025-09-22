package com.keara.chatapp_backend.api.service.impl;

import com.keara.chatapp_backend.api.model.User;
import com.keara.chatapp_backend.api.repository.UserRepository;
import com.keara.chatapp_backend.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepo;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepo.save(user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    @Override
    public Optional<User> findById(Long id) { return userRepo.findById(id); }

    @Override
    public List<User> findAll() { return userRepo.findAll(); }
}
