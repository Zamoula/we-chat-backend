package com.jamel.chat.service;

import com.jamel.chat.domain.User;
import com.jamel.chat.domain.UserStatus;
import com.jamel.chat.dto.DeviceDTO;
import com.jamel.chat.dto.UserRequest;
import com.jamel.chat.dto.UserResponse;
import com.jamel.chat.repositories.UserRepository;
import com.jamel.chat.repositories.UserSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSessionRepository sessionRepository;

    public User createUser(UserRequest userRequest) {
        User user = User.builder()
                .username(userRequest.getUsername())
                .email(userRequest.getEmail())
                .password(userRequest.getPassword())
                .createdAt(Instant.now())
                .status(UserStatus.ONLINE)
                .chatRooms(new HashSet<>())
                .build();

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> getUserById(UUID userId) {
        return userRepository.findById(userId)
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .status(user.getStatus())
                        .createdAt(user.getCreatedAt())
                        .build());
    }

    public Optional<User> updateUser(UUID userId, UserRequest request) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setUsername(request.getUsername());
                    user.setEmail(request.getEmail());
                    user.setPassword(request.getPassword());
                    return userRepository.save(user);
                });
    }

    public boolean deleteUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            return false;
        }
        userRepository.deleteById(userId);
        return true;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<DeviceDTO> devices(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();

        UUID userId = user.getId();

        return sessionRepository.findByUserIdAndRevokedFalse(userId)
                .stream()
                .map(s -> new DeviceDTO(
                        s.getId(),
                        s.getDeviceName(),
                        s.getIpAddress(),
                        s.getLastSeenAt()
                )).toList();
    }
}
