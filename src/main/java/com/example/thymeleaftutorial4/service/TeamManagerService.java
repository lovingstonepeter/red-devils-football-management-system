package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.TeamManagerDTOs.*;
import com.example.thymeleaftutorial4.entity.TeamManager;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamManagerService {

    private final TeamManagerRepository teamManagerRepository;
    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    private Response toDto(TeamManager tm) {
        return new Response(
                tm.getId(), tm.getUsername(), tm.getFullName(), tm.getEmail(),
                tm.getPhoneNumber(), tm.getRole(), tm.getEmploymentStatus(),
                tm.getImageName(), tm.getCreatedAt(), tm.getUpdatedAt()
        );
    }

    public List<Response> getAllTeamManagers() {
        return teamManagerRepository.findAll().stream().map(this::toDto).toList();
    }

    public Response addTeamManager(CreateRequest request) {
        validateUsernameAvailable(request.getUsername());

        TeamManager tm = new TeamManager();
        tm.setUsername(request.getUsername().trim());
        tm.setFullName(request.getFullName().trim());
        tm.setEmail(request.getEmail());
        tm.setPhoneNumber(request.getPhoneNumber());
        tm.setEmploymentStatus(request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE);
        tm.setPassword(passwordEncoder.encode(StringUtils.hasText(request.getPassword()) ? request.getPassword() : "RedDevils2026!"));

        String imageName = imageStorageService.store(request.getImage(), "teammanagers");
        tm.setImageName(imageName);

        return toDto(teamManagerRepository.save(tm));
    }

    public void deleteTeamManagerById(Long id) {
        TeamManager tm = teamManagerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Team Manager not found with ID: " + id));
        if (tm.getImageName() != null) imageStorageService.delete(tm.getImageName());
        teamManagerRepository.delete(tm);
    }

    private void validateUsernameAvailable(String username) {
        String norm = username.trim();
        if (userRepository.findByUsername(norm).isPresent() ||
                coachRepository.findByUsername(norm).isPresent() ||
                teamDoctorRepository.findByUsername(norm).isPresent() ||
                teamManagerRepository.findByUsername(norm).isPresent()) {
            throw new IllegalArgumentException("Username is already taken by another account.");
        }
    }
}