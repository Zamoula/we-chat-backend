package com.jamel.chat.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LoginCreds {
    private String email;
    private String password;
    private String deviceId;
    private String deviceName;
}
