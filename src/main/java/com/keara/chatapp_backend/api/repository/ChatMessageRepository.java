package com.keara.chatapp_backend.api.repository;

import com.keara.chatapp_backend.api.model.ChatMessage;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByTimestampAsc(
            Long senderId, Long receiverId, Long receiverId2, Long senderId2);

    @Modifying
    @Query("""
        UPDATE ChatMessage m
        SET m.read = true
        WHERE m.sender.id = :senderId AND m.receiver.id = :receiverId AND m.read = false
    """)
    void markAsRead(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

    @Query("""
        SELECT m.sender.id, COUNT(m)
        FROM ChatMessage m
        WHERE m.receiver.id = :receiverId AND m.read = false
        GROUP BY m.sender.id
    """)
    List<Object[]> countUnreadByReceiver(@Param("receiverId") Long receiverId);
}
