package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.CoachCreateRequest;
import com.example.thymeleaftutorial4.dto.CoachUpdateRequest;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/coaches")
@RequiredArgsConstructor
public class CoachController {

    private final CoachService coachService;

    // READ: View all coaches (Accessible to all authenticated users)
    @GetMapping
    public String getAllCoaches(Model model) {
        model.addAttribute("coaches", coachService.getAllCoaches());
        return "coaches/list"; // maps to templates/coaches/list.html
    }

    // READ: Admin management view
    @GetMapping("/coachesManage")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageCoaches(Model model) {
        model.addAttribute("coaches", coachService.getAllCoaches());
        model.addAttribute("coachCreateRequest", new CoachCreateRequest());
        model.addAttribute("assistantAccountRequest", new AssistantAccountRequest());
        return "coaches/manage"; // maps to templates/coaches/manage.html
    }

    // CREATE: Add a new coach (Admin only)
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addCoach(@Valid @ModelAttribute CoachCreateRequest request) {
        coachService.addCoach(request);
        return "redirect:/coaches/coachesManage";
    }

    // UPDATE: Update an existing coach (Admin only)
    @PostMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateCoach(@PathVariable Long id, @ModelAttribute CoachUpdateRequest request) {
        coachService.updateCoachById(id, request);
        return "redirect:/coaches/coachesManage";
    }

    // DELETE: Delete a coach by ID (Admin only)
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCoach(@PathVariable Long id) {
        coachService.deleteCoachById(id);
        return "redirect:/coaches/coachesManage";
    }

    @PostMapping("/{id}/assistant")
    @PreAuthorize("hasRole('ADMIN')")
    public String addAssistant(@PathVariable Long id, @ModelAttribute AssistantAccountRequest request) {
        coachService.addAssistant(id, request);
        return "redirect:/coaches/coachesManage";
    }

    @PostMapping("/{id}/assistant/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteAssistant(@PathVariable Long id) {
        coachService.deleteAssistant(id);
        return "redirect:/coaches/coachesManage";
    }
}