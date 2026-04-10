package com.jamel.chat.service;

import com.jamel.chat.domain.*;
import com.jamel.chat.dto.MessageRequest;
import com.jamel.chat.dto.ReadMessageDTO;
import com.jamel.chat.repositories.ChatRoomRepository;
import com.jamel.chat.repositories.MessageRepository;
import com.jamel.chat.repositories.MessageStatusRepository;
import com.jamel.chat.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    private ChatRoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageStatusRepository statusRepository;

    public Message sendMessage(UUID roomId, MessageRequest messageRequest) {
        ChatRoom chatRoom = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Chat room not found: " + roomId));

        User sender = userRepository.findById(messageRequest.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found: " + messageRequest.getSenderId()));

        Message message = Message.builder()
                .chatRoom(chatRoom)
                .edited(Boolean.FALSE)
                .type(messageRequest.getMessageType())
                .content(messageRequest.getContent())
                .timestamp(LocalDateTime.now())
                .sender(sender)
                .statuses(new HashSet<>())
                .build();

        // Get all participants
        ChatRoom roomWithParticipants = roomRepository.findByIdWithParticipants(roomId);
        Set<User> participants = roomWithParticipants.getParticipants();

        log.info("Sender ID: {}", sender.getId());
        log.info("Participants count: {}", participants.size());

        // Create statuses for all participants
        Set<MessageStatus> statuses = createMessageStatuses(message, sender, participants);
        message.setStatuses(statuses);

        log.info("Saving message with {} statuses", statuses.size());
        Message savedMessage = messageRepository.save(message);
        log.info("Message saved successfully with ID: {}", savedMessage.getId());

        return savedMessage;
    }

    public void markMessageAsRead(UUID roomId, ReadMessageDTO readMessageDTO) {
        String email = readMessageDTO.getUser().getEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        Message message = messageRepository.findById(readMessageDTO.getMessage().getId())
                .orElseThrow(() -> new RuntimeException("Message not found: " + readMessageDTO.getMessage().getId()));

        Set<MessageStatus> statuses = message.getStatuses();

        statuses.stream()
                .filter(status -> status.getUser().equals(user))
                .forEach(status -> {
                    status.setStatus(Status.READ);
                    statusRepository.save(status);
                    log.info("Updated status to READ for user {} on message {}", user.getId(), message.getId());
                });
    }

    private Set<MessageStatus> createMessageStatuses(Message message, User sender, Set<User> participants) {
        return participants.stream()
                .map(participant -> {
                    Status statusType = participant.getId().equals(sender.getId())
                            ? Status.SENT
                            : Status.UNREAD;

                    log.info("Creating status for user {} with status {} (sender: {})",
                            participant.getId(), statusType, sender.getId());

                    return MessageStatus.builder()
                            .user(participant)
                            .message(message)
                            .timestamp(message.getTimestamp())
                            .status(statusType)
                            .build();
                })
                .collect(Collectors.toSet());
    }
}