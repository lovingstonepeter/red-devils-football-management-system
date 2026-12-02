package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.TeamDoctorCreateRequest;
import com.example.thymeleaftutorial4.dto.TeamDoctorUpdateRequest;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.service.TeamDoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teamDoctors")
@RequiredArgsConstructor
public class TeamDoctorController {

    private final TeamDoctorService teamDoctorService;

    // READ: View all team doctors (Accessible to all authenticated users)
    @GetMapping
    public String getAllTeamDoctors(Model model) {
        model.addAttribute("teamDoctors", teamDoctorService.getAllTeamDoctors());
        return "teamDoctors/list"; // maps to templates/teamDoctors/list.html
    }

    // READ: Admin management view
    @GetMapping("/teamDoctorManage")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageTeamDoctors(Model model) {
        model.addAttribute("teamDoctors", teamDoctorService.getAllTeamDoctors());
        model.addAttribute("teamDoctorCreateRequest", new TeamDoctorCreateRequest());
        model.addAttribute("assistantAccountRequest", new AssistantAccountRequest());
        return "teamDoctors/manage"; // maps to templates/teamDoctors/manage.html
    }

    // CREATE: Add a new team doctor (Admin only)
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addTeamDoctor(@ModelAttribute TeamDoctorCreateRequest request) {
        teamDoctorService.addTeamDoctor(request);
        return "redirect:/teamDoctors/teamDoctorManage";
    }

    // UPDATE: Update an existing team doctor (Admin only)
    @PostMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateTeamDoctor(@PathVariable Long id, @ModelAttribute TeamDoctorUpdateRequest request) {
        teamDoctorService.updateTeamDoctorById(id, request);
        return "redirect:/teamDoctors/teamDoctorManage";
    }

    // DELETE: Delete a team doctor by ID (Admin only)
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTeamDoctor(@PathVariable Long id) {
        teamDoctorService.deleteTeamDoctorById(id);
        return "redirect:/teamDoctors/teamDoctorManage";
    }

    @PostMapping("/{id}/assistant")
    @PreAuthorize("hasRole('ADMIN')")
    public String addAssistant(@PathVariable Long id, @ModelAttribute AssistantAccountRequest request) {
        teamDoctorService.addAssistant(id, request);
        return "redirect:/teamDoctors/teamDoctorManage";
    }

    @PostMapping("/{id}/assistant/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteAssistant(@PathVariable Long id) {
        teamDoctorService.deleteAssistant(id);
        return "redirect:/teamDoctors/teamDoctorManage";
    }
}