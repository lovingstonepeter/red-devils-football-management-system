package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;

@Controller
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    // WhatsApp-style Club Chat Room view for all authenticated users/staff
    @GetMapping
    public String viewChatRoom(Model model) {
        model.addAttribute("messages", chatService.getActiveMessages());
        return "chat/room";
    }

    // Post a message or media
    @PostMapping("/send")
    public String sendMessage(Principal principal,
                              @RequestParam(required = false) String content,
                              @RequestParam(required = false) MultipartFile media) {
        try {
            chatService.postMessage(principal.getName(), content, media);
        } catch (Exception e) {
            // In production, handle flash attribute error handling
        }
        return "redirect:/chat";
    }

    // User deletes their own post (Soft delete)
    @PostMapping("/delete/{id}")
    public String deleteOwnMessage(@PathVariable Long id, Principal principal) {
        chatService.softDeleteMessage(id, principal.getName());
        return "redirect:/chat";
    }

    // Admin moderation audit room
    @GetMapping("/admin/moderate")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminModerateChat(Model model) {
        model.addAttribute("allMessages", chatService.getAllMessagesForAdmin());
        return "chat/moderate";
    }

    // Admin permanently deletes a post
    @PostMapping("/admin/purge/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String permanentDelete(@PathVariable Long id) {
        chatService.permanentDeleteMessage(id);
        return "redirect:/chat/admin/moderate";
    }
}