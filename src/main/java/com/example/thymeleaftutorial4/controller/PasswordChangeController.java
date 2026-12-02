package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class PasswordChangeController {

    private final UserService userService;

    @GetMapping("/auth/change-password")
    @PreAuthorize("isAuthenticated()")
    public String changePasswordPage() {
        return "auth/change-password";
    }

    @PostMapping("/auth/change-password")
    @PreAuthorize("isAuthenticated()")
    public String updatePassword(Principal principal,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 Model model) {
        try {
            userService.updatePassword(principal.getName(), currentPassword, newPassword);
            return "redirect:/dashboard?passwordUpdated";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/change-password";
        }
    }
}