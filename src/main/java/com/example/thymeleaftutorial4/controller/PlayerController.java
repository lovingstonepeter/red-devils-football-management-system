package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.dto.PlayerRequest;
import com.example.thymeleaftutorial4.service.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    // READ ALL
    @GetMapping
    public String getAllPlayers(Model model) {
        model.addAttribute("players", playerService.getAllPlayers());
        return "players/list";
    }

    // MANAGEMENT PAGE
    @GetMapping("/manage")
    public String managePlayers(Model model) {
        model.addAttribute("players", playerService.getAllPlayers());
        model.addAttribute("playerRequest", new PlayerRequest());

        return "players/manage";
    }

    // CREATE
    @PostMapping("/add")
    public String addPlayer(
            @Valid @ModelAttribute("playerRequest") PlayerRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("players", playerService.getAllPlayers());
            return "players/manage";
        }

        playerService.addPlayer(request);

        return "redirect:/players/manage";
    }

    // UPDATE
    @PostMapping("/update/{id}")
    public String updatePlayer(
            @PathVariable Long id,
            @Valid @ModelAttribute("playerRequest") PlayerRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("players", playerService.getAllPlayers());
            return "players/manage";
        }

        playerService.updatePlayerById(id, request);

        return "redirect:/players/manage";
    }

    // DELETE
    @PostMapping("/delete/{id}")
    public String deletePlayer(@PathVariable Long id) {

        playerService.deletePlayerById(id);

        return "redirect:/players/manage";
    }
}