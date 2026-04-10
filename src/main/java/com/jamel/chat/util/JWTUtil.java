package com.jamel.chat.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JWTUtil {

    @Value("${jwt_secret}")
    private String secret;

    private static final String ISSUER = "WE CHAT APPLICATION";

    public String generateToken(String username, String jti, String deviceId)
            throws IllegalArgumentException, JWTCreationException {

        return JWT.create()
                .withSubject("User Details")
                .withIssuer(ISSUER)
                .withClaim("username", username)
                .withClaim("jti", jti)            // unique session ID
                .withClaim("deviceId", deviceId)  // device identifier
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 86_400_000)) // 24 hours expiry
                .sign(Algorithm.HMAC256(secret));
    }

    public ClaimsDTO validateTokenAndRetrieveClaims(String token)
            throws JWTVerificationException {

        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                .withSubject("User Details")
                .withIssuer(ISSUER)
                .build();

        DecodedJWT jwt = verifier.verify(token);

        return new ClaimsDTO(
                jwt.getClaim("username").asString(),
                jwt.getClaim("jti").asString(),
                jwt.getClaim("deviceId").asString()
        );
    }

    // DTO for returning multiple claims
    public static class ClaimsDTO {
        private final String username;
        private final String jti;
        private final String deviceId;

        public ClaimsDTO(String username, String jti, String deviceId) {
            this.username = username;
            this.jti = jti;
            this.deviceId = deviceId;
        }

        public String getUsername() { return username; }
        public String getJti() { return jti; }
        public String getDeviceId() { return deviceId; }
    }
}