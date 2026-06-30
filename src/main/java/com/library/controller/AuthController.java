package com.library.controller;

import com.library.model.User;
import com.library.repository.AuthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthRepository repo;

    public AuthController(AuthRepository repo) { this.repo = repo; }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        log.info("Login attempt for username={}", username);

        try {
            User user = repo.findByUsername(username);
            if (user != null && user.getPassword().equals(password)) {
                log.info("Login success for username={}", username);
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "role", user.getRole(),
                    "userId", user.getUserId(),
                    "username", user.getUsername()
                ));
            }
            log.warn("Login failed for username={}", username);
            return ResponseEntity.ok(Map.of("success", false));
        } catch (Exception e) {
            log.error("Login error: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}