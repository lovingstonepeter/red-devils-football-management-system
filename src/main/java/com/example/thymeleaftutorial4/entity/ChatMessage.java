package com.example.thymeleaftutorial4.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String senderUsername;

    @Column(nullable = false, length = 1000)
    private String content;

    private String mediaFileName; // For images or videos
    private String mediaType;     // "IMAGE" or "VIDEO"

    @Column(nullable = false)
    private boolean softDeleted = false; // True if user deleted it

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}