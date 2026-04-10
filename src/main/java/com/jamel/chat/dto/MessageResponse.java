package com.jamel.chat.dto;

import com.jamel.chat.domain.MessageType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class MessageResponse {
    private UUID id;
    private String content;
    private MessageType type;
    private Instant timestamp;
    private boolean edited;
    private UUID senderId;
    private String senderUsername;
    private UUID chatRoomId;
}
