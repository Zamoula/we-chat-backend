package com.jamel.chat.security;

import com.jamel.chat.domain.UserSession;
import com.jamel.chat.repositories.UserSessionRepository;
import com.jamel.chat.util.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

@Component
public class JWTFilter extends OncePerRequestFilter {

    @Autowired
    private MyUserDetailService userDetailService;

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private UserSessionRepository sessionRepo;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && !authHeader.isBlank() && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);

            if (jwt.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Token");
                return;
            }

            try {
                // 1. Validate token and extract claims
                JWTUtil.ClaimsDTO claims = jwtUtil.validateTokenAndRetrieveClaims(jwt);
                String username = claims.getUsername();
                String jti = claims.getJti();

                // 2. Verify session exists and is active
                UserSession session = sessionRepo.findByJtiAndRevokedFalse(jti)
                        .orElseThrow(() -> new RuntimeException("Session revoked or invalid"));

                // 3. Update last seen timestamp
                session.setLastSeenAt(Instant.now());
                sessionRepo.save(session);

                // 4. Authenticate user in Spring Security context
                UserDetails userDetails = userDetailService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }

            } catch (RuntimeException exc) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or revoked token");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}

