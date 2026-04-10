package com.jamel.chat.repositories;

import com.jamel.chat.domain.ChatRoom;
import com.jamel.chat.domain.Message;
import com.jamel.chat.domain.MessageType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findByChatRoom(ChatRoom room);

    @Query("SELECT DISTINCT cr FROM Message cr LEFT JOIN FETCH cr.statuses " +
            "WHERE cr.id IN (SELECT cr2.id FROM Message cr2 JOIN cr2.statuses p WHERE p.id = :roomId)")
    List<Message> findByRoomIdWithStatuses(@Param("roomId") UUID roomId);

    // Simple method - finds by chatroom ID
    //List<Message> findByChatroom_IdOrderByTimestampAsc(UUID chatroomId);
    /*

    // Alternative - using Chatroom object
    List<Message> findByChatroomOrderByTimestampAsc(ChatRoom chatroom);

    // With custom query - more control
    @Query("SELECT m FROM Message m WHERE m.chatroom.id = :chatroomId ORDER BY m.timestamp ASC")
    List<Message> findMessagesByChatroom_Id(@Param("chatroomId") UUID chatroomId);

    // Get latest N messages
    @Query("SELECT m FROM Message m WHERE m.chatroom.id = :chatroomId ORDER BY m.timestamp DESC")
    List<Message> findLatestMessagesByChatroom_Id(@Param("chatroomId") UUID chatroomId,
                                                 Pageable pageable);

    // Count messages in chatroom
    long countByChatroom_Id(String chatroomId);

    // Get messages by type (e.g., only CHAT messages)
    List<Message> findByChatroom_IdAndTypeOrderByTimestampAsc(UUID chatroomId,
                                                             MessageType type);

    // Get messages after a certain timestamp (for pagination)
    @Query("SELECT m FROM Message m WHERE m.chatroom.id = :chatroomId " +
            "AND m.timestamp > :afterTimestamp ORDER BY m.timestamp ASC")
    List<Message> findMessagesSince(@Param("chatroomId") UUID chatroomId,
                                    @Param("afterTimestamp") LocalDateTime afterTimestamp);
    */
}

