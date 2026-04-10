package com.jamel.chat.repositories;

import com.jamel.chat.domain.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    List<UserSession> findAllByUserId(UUID userId);

    Optional<UserSession> findByJtiAndRevokedFalse(String jti);

    List<UserSession> findByUserIdAndRevokedFalse(UUID userId);
}

