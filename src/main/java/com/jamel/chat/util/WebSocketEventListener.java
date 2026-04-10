package com.jamel.chat.util;

import com.jamel.chat.domain.Message;
import com.jamel.chat.domain.MessageType;
import com.jamel.chat.domain.UserStatus;
import com.jamel.chat.repositories.ChatRoomRepository;
import com.jamel.chat.repositories.MessageRepository;
import com.jamel.chat.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class WebSocketEventListener {
    @Autowired
    ChatRoomRepository roomRepository;
    @Autowired
    MessageRepository messageRepository;
    @Autowired
    UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketEventListener(SimpMessagingTemplate
                                          messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void
    handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor =
                StompHeaderAccessor.wrap(event.getMessage());
        String username = (String)
                headerAccessor.getSessionAttributes().get("username");
        UUID chatroomId = (UUID)
                headerAccessor.getSessionAttributes().get("chatroomId");

        if (username != null && chatroomId != null) {
            Message chatMessage = new Message();
            chatMessage.setType(MessageType.SYSTEM);
            chatMessage.setSender(userRepository.findByUsername(username).get());
            chatMessage.setChatRoom(roomRepository.getReferenceById(chatroomId));
            chatMessage.setTimestamp(LocalDateTime.now());

            messagingTemplate.convertAndSend(
                    "/topic/chatroom/" + chatroomId,
                    chatMessage
            );
        }
    }
}

