package com.jamel.chat.service;

import com.jamel.chat.domain.ChatRoom;
import com.jamel.chat.domain.Message;
import com.jamel.chat.domain.User;
import com.jamel.chat.dto.ChatRoomRequest;
import com.jamel.chat.repositories.ChatRoomRepository;
import com.jamel.chat.repositories.MessageRepository;
import com.jamel.chat.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatRoomService {

    @Autowired
    private ChatRoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    public ChatRoom createChatRoom(ChatRoomRequest request) {
        ChatRoom room = ChatRoom.builder()
                .name(request.getName())
                .type(request.getType())
                .createdAt(Instant.now())
                .participants(new HashSet<>())
                .build();

        Set<User> participants = request.getParticipants().stream()
                .map(userId -> userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found: " + userId)))
                .collect(Collectors.toSet());

        room.setParticipants(participants);

        return roomRepository.save(room);
    }

    public boolean deleteChatRoom(UUID roomId) {
        if (!roomRepository.existsById(roomId)) {
            return false;
        }
        roomRepository.deleteById(roomId);
        return true;
    }

    @Transactional(readOnly = true)
    public Optional<List<ChatRoom>> getUserChatRooms(UUID userId) {
        return userRepository.findById(userId)
                .map(user -> roomRepository.findByUserIdWithParticipants(user.getId()));
    }

    @Transactional(readOnly = true)
    public Optional<ChatRoom> getChatRoomWithParticipants(UUID roomId) {
        ChatRoom room = roomRepository.findByIdWithParticipants(roomId);
        return Optional.ofNullable(room);
    }

    @Transactional(readOnly = true)
    public Optional<List<Message>> getChatRoomMessages(UUID roomId) {
        return roomRepository.findById(roomId)
                .map(messageRepository::findByChatRoom);
    }

    public Optional<ChatRoom> addParticipant(UUID roomId, UUID participantId) {
        ChatRoom room = roomRepository.findByIdWithParticipants(roomId);
        if (room == null) {
            return Optional.empty();
        }

        return userRepository.findById(participantId)
                .map(user -> {
                    room.addParticipant(user);
                    return roomRepository.save(room);
                });
    }
}