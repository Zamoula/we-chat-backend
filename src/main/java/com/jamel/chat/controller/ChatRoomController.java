package com.jamel.chat.controller;

import com.jamel.chat.domain.ChatRoom;
import com.jamel.chat.domain.Message;
import com.jamel.chat.dto.ChatRoomRequest;
import com.jamel.chat.dto.UserResponse;
import com.jamel.chat.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v0/rooms")
public class ChatRoomController {

    @Autowired
    private ChatRoomService chatRoomService;

    @PostMapping
    public ResponseEntity<ChatRoom> create(@RequestBody ChatRoomRequest request) {
        ChatRoom room = chatRoomService.createChatRoom(request);
        return ResponseEntity.ok(room);
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> delete(@PathVariable UUID roomId) {
        boolean deleted = chatRoomService.deleteChatRoom(roomId);
        return deleted ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<ChatRoom>> retrieveUserChatRooms(@PathVariable UUID userId) {
        return chatRoomService.getUserChatRooms(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{roomId}/participants")
    public ResponseEntity<ChatRoom> retrieveParticipants(@PathVariable UUID roomId) {
        return chatRoomService.getChatRoomWithParticipants(roomId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<Message>> retrieveMessages(@PathVariable UUID roomId) {
        return chatRoomService.getChatRoomMessages(roomId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{roomId}/participate")
    public ResponseEntity<ChatRoom> participate(
            @PathVariable UUID roomId,
            @RequestBody UserResponse participant) {
        return chatRoomService.addParticipant(roomId, participant.getId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}