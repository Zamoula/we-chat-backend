package com.jamel.chat.dto;

import com.jamel.chat.domain.Message;
import com.jamel.chat.domain.User;
import lombok.Data;

@Data
public class ReadMessageDTO {
    Message message;
    User user;
}
