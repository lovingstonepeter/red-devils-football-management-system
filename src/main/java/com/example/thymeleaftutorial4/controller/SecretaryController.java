package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.SecretaryDTOs.CreateRequest;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.service.SecretaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/secretaries")
@RequiredArgsConstructor
public class SecretaryController {

    private final SecretaryService secretaryService;

    @GetMapping
    public String getAllSecretaries(Model model) {
        model.addAttribute("secretaries", secretaryService.getAllSecretaries());
        return "secretaries/list";
    }

    @GetMapping("/manage")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageSecretaries(Model model) {
        model.addAttribute("secretaries", secretaryService.getAllSecretaries());
        model.addAttribute("secretaryCreateRequest", new CreateRequest());
        model.addAttribute("assistantAccountRequest", new AssistantAccountRequest());
        return "secretaries/manage";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addSecretary(@ModelAttribute CreateRequest request) {
        secretaryService.addSecretary(request);
        return "redirect:/secretaries/manage";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSecretary(@PathVariable Long id) {
        secretaryService.deleteSecretaryById(id);
        return "redirect:/secretaries/manage";
    }

    @PostMapping("/{id}/assistant")
    @PreAuthorize("hasRole('ADMIN')")
    public String addAssistant(@PathVariable Long id, @ModelAttribute AssistantAccountRequest request) {
        secretaryService.addAssistant(id, request);
        return "redirect:/secretaries/manage";
    }

    @PostMapping("/{id}/assistant/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteAssistant(@PathVariable Long id) {
        secretaryService.deleteAssistant(id);
        return "redirect:/secretaries/manage";
    }
}