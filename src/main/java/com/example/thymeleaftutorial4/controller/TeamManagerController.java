package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.TeamManagerDTOs.CreateRequest;
import com.example.thymeleaftutorial4.service.TeamManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teamManagers")
@RequiredArgsConstructor
public class TeamManagerController {

    private final TeamManagerService teamManagerService;

    @GetMapping
    public String getAllTeamManagers(Model model) {
        model.addAttribute("teamManagers", teamManagerService.getAllTeamManagers());
        return "teamManagers/list";
    }

    @GetMapping("/manage")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageTeamManagers(Model model) {
        model.addAttribute("teamManagers", teamManagerService.getAllTeamManagers());
        model.addAttribute("teamManagerCreateRequest", new CreateRequest());
        return "teamManagers/manage";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addTeamManager(@ModelAttribute CreateRequest request) {
        teamManagerService.addTeamManager(request);
        return "redirect:/teamManagers/manage";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTeamManager(@PathVariable Long id) {
        teamManagerService.deleteTeamManagerById(id);
        return "redirect:/teamManagers/manage";
    }
}