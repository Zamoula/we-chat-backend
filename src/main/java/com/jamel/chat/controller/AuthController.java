package com.jamel.chat.controller;

import com.jamel.chat.domain.User;
import com.jamel.chat.domain.UserSession;
import com.jamel.chat.dto.AuthResponse;
import com.jamel.chat.dto.LoginCreds;
import com.jamel.chat.dto.UserRequest;
import com.jamel.chat.dto.UserResponse;
import com.jamel.chat.repositories.UserRepository;
import com.jamel.chat.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v0/authenticate")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerHandler(
            @RequestBody UserRequest user,
            HttpServletRequest http
            ) {
        AuthResponse response = authService.register(user, http);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginHandler(
            @RequestBody LoginCreds credentials,
            HttpServletRequest http
            ) {
        AuthResponse response = authService.login(credentials, http);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logoutCurrentDevice(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && !authHeader.isBlank() && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authService.logoutCurrentDevice(token);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/me/devices/{sessionId}")
    public ResponseEntity<Void> logoutDevice(@PathVariable UUID sessionId, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        authService.logoutDevice(sessionId, user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        authService.logoutAllDevices(user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<UserSession>> sessionHistory(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(authService.getSessionHistory(user));
    }
}