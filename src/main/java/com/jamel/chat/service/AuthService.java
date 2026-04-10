package com.jamel.chat.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.jamel.chat.domain.User;
import com.jamel.chat.domain.UserSession;
import com.jamel.chat.domain.UserStatus;
import com.jamel.chat.dto.AuthResponse;
import com.jamel.chat.dto.LoginCreds;
import com.jamel.chat.dto.UserRequest;
import com.jamel.chat.repositories.UserRepository;
import com.jamel.chat.repositories.UserSessionRepository;
import com.jamel.chat.util.IpUtils;
import com.jamel.chat.util.JWTUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthResponse register(UserRequest userRequest, HttpServletRequest request) {
        // 1. Create user
        User user = User.builder()
                .username(userRequest.getUsername())
                .email(userRequest.getEmail())
                .bio("I Joined !")
                .phone(null)
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .createdAt(Instant.now())
                .status(UserStatus.ONLINE)
                .chatRooms(new HashSet<>())
                .build();

        User savedUser = userRepository.save(user);

        // 2. Generate session info
        String jti = UUID.randomUUID().toString();
        String deviceId = userRequest.getDeviceId(); // frontend-provided, or generate UUID.randomUUID().toString()
        String deviceName = userRequest.getDeviceName(); // e.g., "Chrome on Windows"
        String ipAddress = IpUtils.getClientIp(request);

        // 3. Persist session
        UserSession session = new UserSession();
        session.setUserId(savedUser.getId());
        session.setJti(jti);
        session.setDeviceId(deviceId);
        session.setDeviceName(deviceName);
        session.setIpAddress(ipAddress);
        session.setUserAgent(request.getHeader("User-Agent"));
        userSessionRepository.save(session);

        // 4. Generate JWT with jti + deviceId
        String token = jwtUtil.generateToken(savedUser.getEmail(), jti, deviceId);

        // 5. Return auth response
        return AuthResponse.builder()
                .accessToken(token)
                .user(savedUser)
                .build();
    }

    public AuthResponse login(LoginCreds credentials, HttpServletRequest request) {
        try {
            // 1. Authenticate
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            credentials.getEmail(),
                            credentials.getPassword()
                    );
            authenticationManager.authenticate(authToken);

            // 2. Fetch user
            User user = userRepository.findByEmail(credentials.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 3. Update status
            user.setStatus(UserStatus.ONLINE);
            userRepository.save(user);

            // 4. Generate session info
            String jti = UUID.randomUUID().toString();
            String deviceId = credentials.getDeviceId(); // frontend generates this per device
            String deviceName = credentials.getDeviceName(); // e.g., "Chrome on Windows"
            String ipAddress = IpUtils.getClientIp(request);

            // 5. Persist session
            UserSession session = new UserSession();
            session.setUserId(user.getId());
            session.setJti(jti);
            session.setDeviceId(deviceId);
            session.setDeviceName(deviceName);
            session.setIpAddress(ipAddress);
            session.setUserAgent(request.getHeader("User-Agent"));
            userSessionRepository.save(session);

            // 6. Generate JWT
            String token = jwtUtil.generateToken(user.getEmail(), jti, deviceId);

            // 7. Build response
            return AuthResponse.builder()
                    .accessToken(token)
                    .user(user)
                    .build();

        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    public void logoutCurrentDevice(String token) {
        if (token == null || token.isBlank()) return;

        try {
            JWTUtil.ClaimsDTO claims = jwtUtil.validateTokenAndRetrieveClaims(token);
            String jti = claims.getJti();

            userSessionRepository.findByJtiAndRevokedFalse(jti)
                    .ifPresent(session -> {
                        session.setRevoked(true);
                        userSessionRepository.save(session);
                    });

        } catch (JWTVerificationException e) {
            throw new RuntimeException("Invalid token");
        }
    }

    public void logoutDevice(UUID sessionId, User user) {
        UserSession session = userSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (!session.getUserId().equals(user.getId())) {
            throw new AccessDeniedException("Not your device");
        }

        session.setRevoked(true);
        userSessionRepository.save(session);
    }

    public void logoutAllDevices(User user) {
        userSessionRepository.findByUserIdAndRevokedFalse(user.getId())
                .forEach(session -> session.setRevoked(true));
        userSessionRepository.flush();
    }

    public List<UserSession> getSessionHistory(User user) {
        return userSessionRepository.findAllByUserId(user.getId());
    }

}
