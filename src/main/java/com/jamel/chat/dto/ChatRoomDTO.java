package com.jamel.chat.dto;

import com.jamel.chat.domain.ChatRoom;
import com.jamel.chat.domain.ChatRoomType;
import lombok.Data;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
public class ChatRoomDTO {
    private UUID id;
    private String name;
    private ChatRoomType type;
    private List<ParticipantDTO> participants;

    public ChatRoomDTO(ChatRoom chatRoom) {
        this.id = chatRoom.getId();
        this.name = chatRoom.getName();
        this.type = chatRoom.getType();
        this.participants = chatRoom.getParticipants().stream()
                .map((u) -> {
                    ParticipantDTO p = new ParticipantDTO(u.getId(), u.getUsername(), u.getStatus());
                    return p;
                }).toList();
    }
}
