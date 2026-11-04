package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.entity.ChatMessage;
import com.example.thymeleaftutorial4.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ImageStorageService fileStorageService; // Reused for general file storage

    // Expanded WhatsApp-style accepted MIME types
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of("video/mp4", "video/webm", "video/ogg", "video/quicktime");
    private static final Set<String> ALLOWED_AUDIO_TYPES = Set.of("audio/mpeg", "audio/wav", "audio/ogg", "audio/aac", "audio/mp4");
    private static final Set<String> ALLOWED_DOC_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain",
            "application/zip"
    );

    public List<ChatMessage> getActiveMessages() {
        return chatMessageRepository.findBySoftDeletedFalseOrderByCreatedAtAsc();
    }

    public List<ChatMessage> getAllMessagesForAdmin() {
        return chatMessageRepository.findAllByOrderByCreatedAtDesc();
    }

    public void postMessage(String username, String content, MultipartFile file) {
        if ((content == null || content.isBlank()) && (file == null || file.isEmpty())) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }

        ChatMessage message = new ChatMessage();
        message.setSenderUsername(username);
        message.setContent(content != null ? content.trim() : "");

        if (file != null && !file.isEmpty()) {
            String contentType = file.getContentType();

            // Max file size check (e.g., 50MB limit)
            if (file.getSize() > 50 * 1024 * 1024) {
                throw new IllegalArgumentException("File size cannot exceed 50MB.");
            }

            if (contentType != null) {
                if (ALLOWED_IMAGE_TYPES.contains(contentType)) {
                    message.setMediaType("IMAGE");
                } else if (ALLOWED_VIDEO_TYPES.contains(contentType)) {
                    message.setMediaType("VIDEO");
                } else if (ALLOWED_AUDIO_TYPES.contains(contentType)) {
                    message.setMediaType("AUDIO");
                } else if (ALLOWED_DOC_TYPES.contains(contentType) || contentType.startsWith("application/")) {
                    message.setMediaType("DOCUMENT");
                } else {
                    throw new IllegalArgumentException("Unsupported file format.");
                }
            } else {
                message.setMediaType("DOCUMENT");
            }

            message.setMediaFileName(fileStorageService.store(file, "chat/files"));
        }

        chatMessageRepository.save(message);
    }

    public void softDeleteMessage(Long messageId, String currentUsername) {
        ChatMessage msg = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found."));

        if (!msg.getSenderUsername().equals(currentUsername)) {
            throw new IllegalStateException("You can only delete your own messages.");
        }

        msg.setSoftDeleted(true);
        chatMessageRepository.save(msg);
    }

    public void permanentDeleteMessage(Long messageId) {
        ChatMessage msg = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found."));

        if (msg.getMediaFileName() != null) {
            fileStorageService.delete(msg.getMediaFileName());
        }
        chatMessageRepository.delete(msg);
    }
}