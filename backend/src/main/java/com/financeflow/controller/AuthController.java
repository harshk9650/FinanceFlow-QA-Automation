package com.financeflow.controller;

import com.financeflow.config.AuthStore;
import com.financeflow.dto.Dtos.*;
import com.financeflow.model.User;
import com.financeflow.repo.UserRepo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepo users;
    private final BCryptPasswordEncoder encoder;
    private final AuthStore store;

    public AuthController(UserRepo users, BCryptPasswordEncoder encoder, AuthStore store) {
        this.users = users;
        this.encoder = encoder;
        this.store = store;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        return users.findByEmail(req.email())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(new AuthResponse(store.issue(u), u.getName(), u.getEmail())))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid email or password")));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (users.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already registered"));
        }
        User u = new User();
        u.setName(req.name());
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        users.save(u);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(store.issue(u), u.getName(), u.getEmail()));
    }
}
