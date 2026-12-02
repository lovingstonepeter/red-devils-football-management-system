package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.TeamManagerDTOs.*;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.entity.TeamManager;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TeamManagerService {

    private final TeamManagerRepository teamManagerRepository;
    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final PlayerRepository playerRepository;
    private final TreasurerRepository treasurerRepository;
    private final SecretaryRepository secretaryRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    private Response toDto(TeamManager tm) {
        return new Response(
                tm.getId(), tm.getUsername(), tm.getFullName(), tm.getEmail(),
                tm.getPhoneNumber(), tm.getRole(), tm.getEmploymentStatus(),
                tm.getImageName(), tm.getCreatedAt(), tm.getUpdatedAt(),
                tm.getAssistantTeamManager() != null ? tm.getAssistantTeamManager().getId() : null,
                tm.getAssistantTeamManager() != null ? tm.getAssistantTeamManager().getUsername() : null,
                tm.getAssistantTeamManager() != null ? tm.getAssistantTeamManager().getFullName() : null
        );
    }

    public List<Response> getAllTeamManagers() {
        return teamManagerRepository.findByRole(Role.TEAM_MANAGER).stream().map(this::toDto).toList();
    }

    public Response addTeamManager(CreateRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername())
                || !StringUtils.hasText(request.getFullName())
                || !StringUtils.hasText(request.getPassword())) {
            throw new IllegalArgumentException("Username, full name, and password are required.");
        }
        validatePassword(request.getPassword());
        validateUsernameAvailable(request.getUsername());

        TeamManager tm = new TeamManager();
        tm.setUsername(request.getUsername().trim());
        tm.setFullName(request.getFullName().trim());
        tm.setEmail(request.getEmail());
        tm.setPhoneNumber(request.getPhoneNumber());
        tm.setEmploymentStatus(request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE);
        tm.setPassword(passwordEncoder.encode(request.getPassword()));
        tm.setMustChangePassword(true);

        String imageName = imageStorageService.store(request.getImage(), "teammanagers");
        tm.setImageName(imageName);

        return toDto(teamManagerRepository.save(tm));
    }

    public void addAssistant(Long primaryManagerId, AssistantAccountRequest request) {
        TeamManager primary = findTeamManager(primaryManagerId);
        requirePrimaryManager(primary);
        validateAssistantRequest(request);
        if (primary.getAssistantTeamManager() != null) {
            throw new IllegalStateException("This team manager already has an assistant.");
        }
        validateUsernameAvailable(request.getUsername());
        TeamManager assistant = new TeamManager();
        assistant.setUsername(request.getUsername().trim());
        assistant.setFullName(request.getFullName().trim());
        assistant.setPassword(passwordEncoder.encode(request.getPassword()));
        assistant.setRole(Role.ASSISTANT_TEAM_MANAGER);
        assistant.setEmploymentStatus(EmploymentStatus.ACTIVE);
        assistant.setMustChangePassword(true);
        assistant.setPrimaryTeamManager(primary);
        teamManagerRepository.save(assistant);
    }

    public void deleteAssistant(Long primaryManagerId) {
        TeamManager primary = findTeamManager(primaryManagerId);
        requirePrimaryManager(primary);
        TeamManager assistant = teamManagerRepository.findByPrimaryTeamManager_Id(primaryManagerId)
                .orElseThrow(() -> new IllegalArgumentException("This team manager does not have an assistant."));
        teamManagerRepository.delete(assistant);
    }

    public void deleteTeamManagerById(Long id) {
        TeamManager tm = findTeamManager(id);
        requirePrimaryManager(tm);
        if (tm.getAssistantTeamManager() != null) {
            throw new IllegalStateException("Remove the assistant team manager before deleting the primary team manager.");
        }
        if (tm.getImageName() != null) imageStorageService.delete(tm.getImageName());
        teamManagerRepository.delete(tm);
    }

    private void validateUsernameAvailable(String username) {
        String norm = username.trim();
        if (userRepository.findByUsername(norm).isPresent() ||
                coachRepository.findByUsername(norm).isPresent() ||
                teamDoctorRepository.findByUsername(norm).isPresent() ||
                playerRepository.findByUsername(norm).isPresent() ||
                treasurerRepository.findByUsername(norm).isPresent() ||
                secretaryRepository.findByUsername(norm).isPresent() ||
                teamManagerRepository.findByUsername(norm).isPresent()) {
            throw new IllegalArgumentException("Username is already taken by another account.");
        }
    }

    private TeamManager findTeamManager(Long id) {
        return teamManagerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Team Manager not found with ID: " + id));
    }

    private void requirePrimaryManager(TeamManager manager) {
        if (manager.getRole() != Role.TEAM_MANAGER) {
            throw new IllegalArgumentException("The selected account is not a primary team manager.");
        }
    }

    private void validateAssistantRequest(AssistantAccountRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername())
                || !StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException("Assistant username and full name are required.");
        }
        validatePassword(request.getPassword());
    }

    private void validatePassword(String password) {
        if (!StringUtils.hasText(password) || password.length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
    }
}