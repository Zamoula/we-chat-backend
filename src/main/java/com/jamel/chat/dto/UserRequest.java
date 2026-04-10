package com.jamel.chat.dto;

import com.jamel.chat.domain.ChatRoom;
import com.jamel.chat.domain.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class UserRequest {
    private String username;
    private String email;
    private String password;
    private String deviceId;
    private String deviceName;
}
