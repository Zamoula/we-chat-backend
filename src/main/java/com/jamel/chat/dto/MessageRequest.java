package com.jamel.chat.dto;

import com.jamel.chat.domain.MessageType;
import lombok.Data;

import java.util.UUID;

@Data
public class MessageRequest {
    private String content;
    private MessageType messageType;
    private UUID senderId;
}
