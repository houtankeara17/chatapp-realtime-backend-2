package com.keara.chatapp_backend.api.controller;

import com.keara.chatapp_backend.api.dto.UserDTO;
import com.keara.chatapp_backend.api.mapper.AppMapper;
import com.keara.chatapp_backend.api.model.User;
import com.keara.chatapp_backend.base.PayloadApi;
import com.keara.chatapp_backend.api.repository.UserRepository;
import com.keara.chatapp_backend.api.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
    private final UserRepository userRepo;
    private final JwtTokenProvider jwtProvider;
    private final AppMapper mapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public ResponseEntity<PayloadApi<UserDTO>> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String nickname = payload.getOrDefault("nickname", username);

        if (userRepo.existsByUsername(username)) {
            return ResponseEntity.badRequest().body(
                    PayloadApi.<UserDTO>builder()
                            .success(false)
                            .code(400)
                            .message("Username already exists")
                            .error("username_exists")
                            .payload(null)
                            .build()
            );
        }

        User u = new User();
        u.setUsername(username);
        u.setNickname(nickname);
        u.setPassword(passwordEncoder.encode(password));
        User saved = userRepo.save(u);

        UserDTO dto = mapper.toUserDTO(saved);

        return ResponseEntity.ok(
                PayloadApi.<UserDTO>builder()
                        .success(true)
                        .code(200)
                        .message("Registration successful")
                        .error(null)
                        .payload(dto)
                        .build()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<PayloadApi<Map<String, Object>>> login(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");

        var userOpt = userRepo.findByUsername(username);
        if (userOpt.isEmpty() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            return ResponseEntity.status(401).body(
                    PayloadApi.<Map<String, Object>>builder()
                            .success(false)
                            .code(401)
                            .message("Invalid credentials")
                            .error("invalid_credentials")
                            .payload(null)
                            .build()
            );
        }

        var user = userOpt.get();
        String token = jwtProvider.generateToken(user.getUsername(), user.getId());
        UserDTO dto = mapper.toUserDTO(user);

        return ResponseEntity.ok(
                PayloadApi.<Map<String, Object>>builder()
                        .success(true)
                        .code(200)
                        .message("Login successful")
                        .error(null)
                        .payload(Map.of(
                                "user", dto,
                                "token", token
                        ))
                        .build()
        );
    }

    @GetMapping("/users")
    public ResponseEntity<PayloadApi<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userRepo.findAll()
                .stream()
                .map(mapper::toUserDTO)
                .toList();

        return ResponseEntity.ok(
                PayloadApi.<List<UserDTO>>builder()
                        .success(true)
                        .code(200)
                        .message("Fetched all users")
                        .error(null)
                        .payload(users)
                        .build()
        );
    }

    // ✅ Get single user by ID safely
    @GetMapping("/users/{id}")
    public ResponseEntity<PayloadApi<UserDTO>> getUserById(@PathVariable Long id) {
        return userRepo.findById(id)
                .map(user -> ResponseEntity.ok(
                        PayloadApi.<UserDTO>builder()
                                .success(true)
                                .code(200)
                                .message("Fetched user")
                                .error(null)
                                .payload(mapper.toUserDTO(user))
                                .build()
                ))
                .orElseGet(() -> ResponseEntity.status(404).body(
                        PayloadApi.<UserDTO>builder()
                                .success(false)
                                .code(404)
                                .message("User not found")
                                .error("user_not_found")
                                .payload(null)
                                .build()
                ));
    }


    @GetMapping("/me")
    public ResponseEntity<PayloadApi<UserDTO>> me(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(
                    PayloadApi.<UserDTO>builder()
                            .success(false)
                            .code(401)
                            .message("Missing or invalid Authorization header")
                            .error("unauthorized")
                            .payload(null)
                            .build()
            );
        }

        String token = authHeader.substring(7); // remove "Bearer "
        if (!jwtProvider.validateToken(token)) {
            return ResponseEntity.status(401).body(
                    PayloadApi.<UserDTO>builder()
                            .success(false)
                            .code(401)
                            .message("Invalid or expired token")
                            .error("invalid_token")
                            .payload(null)
                            .build()
            );
        }

        String username = jwtProvider.getUsername(token);
        var userOpt = userRepo.findByUsername(username);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(
                    PayloadApi.<UserDTO>builder()
                            .success(false)
                            .code(404)
                            .message("User not found")
                            .error("user_not_found")
                            .payload(null)
                            .build()
            );
        }

        return ResponseEntity.ok(
                PayloadApi.<UserDTO>builder()
                        .success(true)
                        .code(200)
                        .message("Fetched current user")
                        .error(null)
                        .payload(mapper.toUserDTO(userOpt.get()))
                        .build()
        );
    }

}
