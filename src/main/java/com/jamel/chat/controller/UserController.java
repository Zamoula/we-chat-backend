package com.jamel.chat.controller;

import com.jamel.chat.domain.User;
import com.jamel.chat.dto.DeviceDTO;
import com.jamel.chat.dto.UserRequest;
import com.jamel.chat.dto.UserResponse;
import com.jamel.chat.repositories.UserRepository;
import com.jamel.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v0/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> create(@RequestBody UserRequest userRequest) {
        User user = userService.createUser(userRequest);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> retrieve(@PathVariable UUID userId) {
        return userService.getUserById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{userId}")
    public ResponseEntity<User> update(
            @PathVariable UUID userId,
            @RequestBody UserRequest request) {
        return userService.updateUser(userId, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> delete(@PathVariable UUID userId) {
        boolean deleted = userService.deleteUser(userId);
        return deleted ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/info")
    public ResponseEntity<User> getUserDetails() {
        String email = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        return userService.getUserByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/devices")
    @ResponseBody
    public List<DeviceDTO> getDevices(Authentication auth) {
        return userService.devices(auth);
    }
}
