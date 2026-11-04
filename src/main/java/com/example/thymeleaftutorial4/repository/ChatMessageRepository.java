package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // For standard users/staff: fetch non-soft-deleted messages in chronological order
    List<ChatMessage> findBySoftDeletedFalseOrderByCreatedAtAsc();

    // For admins to review all messages including soft-deleted ones
    List<ChatMessage> findAllByOrderByCreatedAtDesc();
}