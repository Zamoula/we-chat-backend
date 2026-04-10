package com.jamel.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class DeviceDTO {
    private UUID id;
    private String deviceName;
    private String ipAddress;
    private Instant lastSeenAt;
}
