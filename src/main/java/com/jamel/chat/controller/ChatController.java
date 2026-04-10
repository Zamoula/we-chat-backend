package com.jamel.chat.controller;

import com.jamel.chat.domain.Message;
import com.jamel.chat.dto.MessageRequest;
import com.jamel.chat.dto.ReadMessageDTO;
import com.jamel.chat.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatService chatService;

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{roomId}/sendMessage")
    public void sendMessage(
            @DestinationVariable("roomId") String roomIdStr,
            @Payload MessageRequest messageRequest) {

        log.info("=== sendMessage called ===");
        log.info("Room ID: {}", roomIdStr);
        log.info("Message: {}", messageRequest);

        UUID roomId = UUID.fromString(roomIdStr);
        Message savedMessage = chatService.sendMessage(roomId, messageRequest);

        messagingTemplate.convertAndSend("/topic/chatroom/" + roomId, savedMessage);
        log.info("Message sent to topic /topic/chatroom/{}", roomId);
    }

    @MessageMapping("/chat/{roomId}/readMessage")
    public void readMessage(
            @DestinationVariable("roomId") String roomIdStr,
            @Payload ReadMessageDTO readMessageDTO) {

        log.info("=== readMessage called ===");
        log.info("Room ID: {}", roomIdStr);

        UUID roomId = UUID.fromString(roomIdStr);
        chatService.markMessageAsRead(roomId, readMessageDTO);

        messagingTemplate.convertAndSend("/topic/chatroom/" + roomId, readMessageDTO);
    }
}
