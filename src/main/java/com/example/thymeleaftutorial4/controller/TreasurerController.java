package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.TreasurerDTOs.CreateRequest;
import com.example.thymeleaftutorial4.service.TreasurerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/treasurers")
@RequiredArgsConstructor
public class TreasurerController {

    private final TreasurerService treasurerService;

    @GetMapping
    public String getAllTreasurers(Model model) {
        model.addAttribute("treasurers", treasurerService.getAllTreasurers());
        return "treasurers/list";
    }

    @GetMapping("/manage")
    @PreAuthorize("hasRole('ADMIN')")
    public String manageTreasurers(Model model) {
        model.addAttribute("treasurers", treasurerService.getAllTreasurers());
        model.addAttribute("treasurerCreateRequest", new CreateRequest());
        return "treasurers/manage";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addTreasurer(@ModelAttribute CreateRequest request) {
        treasurerService.addTreasurer(request);
        return "redirect:/treasurers/manage";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTreasurer(@PathVariable Long id) {
        treasurerService.deleteTreasurerById(id);
        return "redirect:/treasurers/manage";
    }
}