package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.CoachCreateRequest;
import com.example.thymeleaftutorial4.dto.CoachUpdateRequest;
import com.example.thymeleaftutorial4.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    public String manageCoaches(Model model) {
        model.addAttribute("coaches", coachService.getAllCoaches());
        model.addAttribute("coachCreateRequest", new CoachCreateRequest());
        return "coaches/manage"; // maps to templates/coaches/manage.html
    }

    // CREATE: Add a new coach (Admin only)
    @PostMapping("/add")
    public String addCoach(@Valid @ModelAttribute CoachCreateRequest request) {
        coachService.addCoach(request);
        return "redirect:/coaches/coachesManage";
    }

    // UPDATE: Update an existing coach (Admin only)
    @PostMapping("/update/{id}")
    public String updateCoach(@PathVariable Long id, @ModelAttribute CoachUpdateRequest request) {
        coachService.updateCoachById(id, request);
        return "redirect:/coaches/coachesManage";
    }

    // DELETE: Delete a coach by ID (Admin only)
    @GetMapping("/delete/{id}")
    public String deleteCoach(@PathVariable Long id) {
        coachService.deleteCoachById(id);
        return "redirect:/coaches/coachesManage";
    }
}