package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;
import com.example.thymeleaftutorial4.repository.TreasurerRepository;
import com.example.thymeleaftutorial4.repository.SecretaryRepository;
import com.example.thymeleaftutorial4.repository.TeamManagerRepository;
import com.example.thymeleaftutorial4.repository.UserRepository;
import com.example.thymeleaftutorial4.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final TreasurerRepository treasurerRepository;
    private final SecretaryRepository secretaryRepository;
    private final TeamManagerRepository teamManagerRepository;
    private final UserService userService;

    // View all staff accounts and account reset panel
    @GetMapping("/manage")
    public String manageUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("coaches", coachRepository.findAll());
        model.addAttribute("teamDoctors", teamDoctorRepository.findAll());
        model.addAttribute("treasurers", treasurerRepository.findAll());
        model.addAttribute("secretaries", secretaryRepository.findAll());
        model.addAttribute("teamManagers", teamManagerRepository.findAll());
        return "users/manage";
    }

    // DELETE / DEACTIVATE: Deactivate a staff account
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUserById(id);
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully deactivated.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/users/manage";
    }

    // RESET PASSWORD across all roles (Admins, Coaches, Doctors, Treasurers, Secretaries, Managers)
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String username, @RequestParam String newPassword) {
        userService.resetPasswordByUsername(username, newPassword);
        return "redirect:/users/manage?resetSuccess";
    }

    @PostMapping("/it-handler")
    public String createItHandler(
            @RequestParam String username,
            @RequestParam String password
    ) {
        userService.createItHandler(username, password);
        return "redirect:/users/manage?itHandlerCreated";
    }

}