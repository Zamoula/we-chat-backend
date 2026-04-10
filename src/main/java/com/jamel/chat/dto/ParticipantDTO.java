package com.jamel.chat.dto;

import com.jamel.chat.domain.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParticipantDTO {
    private UUID id;
    private String username;
    private UserStatus status;
}
