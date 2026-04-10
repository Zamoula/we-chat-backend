package com.jamel.chat.dto;

import com.jamel.chat.domain.ChatRoomType;
import com.jamel.chat.domain.User;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
public class ChatRoomRequest {
    private String name;
    private ChatRoomType type;
    private Set<UUID> participants;
}
