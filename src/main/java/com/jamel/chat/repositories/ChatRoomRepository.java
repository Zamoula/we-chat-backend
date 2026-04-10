package com.jamel.chat.repositories;

import com.jamel.chat.domain.ChatRoom;
import com.jamel.chat.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, UUID> {

    @Query("SELECT c FROM ChatRoom c JOIN FETCH c.participants WHERE c.id = :id")
    ChatRoom findByIdWithParticipants(@Param("id") UUID id);

    @Query("SELECT DISTINCT cr FROM ChatRoom cr LEFT JOIN FETCH cr.participants " +
            "WHERE cr.id IN (SELECT cr2.id FROM ChatRoom cr2 JOIN cr2.participants p WHERE p.id = :userId)")
    List<ChatRoom> findByUserIdWithParticipants(@Param("userId") UUID userId);
}
