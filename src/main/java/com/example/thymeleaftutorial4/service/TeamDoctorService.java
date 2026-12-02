package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.TeamDoctorCreateRequest;
import com.example.thymeleaftutorial4.dto.TeamDoctorResponse;
import com.example.thymeleaftutorial4.dto.TeamDoctorUpdateRequest;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.entity.TeamDoctor;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.PlayerRepository;
import com.example.thymeleaftutorial4.repository.SecretaryRepository;
import com.example.thymeleaftutorial4.repository.TeamManagerRepository;
import com.example.thymeleaftutorial4.repository.TreasurerRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;
import com.example.thymeleaftutorial4.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class TeamDoctorService {

    private final TeamDoctorRepository teamDoctorRepository;
    private final CoachRepository coachRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;
    private final TreasurerRepository treasurerRepository;
    private final SecretaryRepository secretaryRepository;
    private final TeamManagerRepository teamManagerRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    // Convert Entity -> Response DTO.
    // Never return the password hash.
    private TeamDoctorResponse toDto(TeamDoctor teamDoctor) {
        return new TeamDoctorResponse(
                teamDoctor.getId(),
                teamDoctor.getUsername(),
                teamDoctor.getFullName(),
                teamDoctor.getEmail(),
                teamDoctor.getPhoneNumber(),
                teamDoctor.getRole(),
                teamDoctor.getEmploymentStatus(),
                teamDoctor.getProfessionalRegistrationNumber(),
                teamDoctor.getImageName(),
                teamDoctor.getCreatedAt(),
                teamDoctor.getUpdatedAt(),
                teamDoctor.getAssistantTeamDoctor() != null ? teamDoctor.getAssistantTeamDoctor().getId() : null,
                teamDoctor.getAssistantTeamDoctor() != null ? teamDoctor.getAssistantTeamDoctor().getUsername() : null,
                teamDoctor.getAssistantTeamDoctor() != null ? teamDoctor.getAssistantTeamDoctor().getFullName() : null
        );
    }

    // READ: Fetch all team doctors.
    public List<TeamDoctorResponse> getAllTeamDoctors() {
        return teamDoctorRepository.findByRole(Role.TEAM_DOCTOR)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // READ: Fetch one team doctor.
    public TeamDoctorResponse getTeamDoctorById(Long id) {
        TeamDoctor teamDoctor = findTeamDoctor(id);
        requirePrimaryDoctor(teamDoctor);
        return toDto(teamDoctor);
    }

    // CREATE: Add a team doctor.
    public TeamDoctorResponse addTeamDoctor(
            TeamDoctorCreateRequest request
    ) {

        validateCreateRequest(request);

        validateUsernameAvailable(request.getUsername(), null);

        TeamDoctor teamDoctor = new TeamDoctor();

        teamDoctor.setUsername(request.getUsername().trim());

        teamDoctor.setFullName(request.getFullName().trim());

        teamDoctor.setEmail(
                normalizeOptional(request.getEmail())
        );

        teamDoctor.setPhoneNumber(
                normalizeOptional(request.getPhoneNumber())
        );

        teamDoctor.setEmploymentStatus(
                request.getEmploymentStatus() != null
                        ? request.getEmploymentStatus()
                        : EmploymentStatus.ACTIVE
        );

        teamDoctor.setProfessionalRegistrationNumber(
                normalizeOptional(
                        request.getProfessionalRegistrationNumber()
                )
        );

        // Encode the raw password exactly once.
        teamDoctor.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        teamDoctor.setMustChangePassword(true);

        String imageName = imageStorageService.store(
                request.getImage(),
                "teamdoctors"
        );

        teamDoctor.setImageName(imageName);

        TeamDoctor savedTeamDoctor =
                teamDoctorRepository.save(teamDoctor);

        return toDto(savedTeamDoctor);
    }

    // UPDATE: Update a team doctor by ID.
    public TeamDoctorResponse updateTeamDoctorById(
            Long id,
            TeamDoctorUpdateRequest request
    ) {

        validateUpdateRequest(request);

        TeamDoctor teamDoctor = findTeamDoctor(id);
        requirePrimaryDoctor(teamDoctor);

        validateUsernameAvailable(request.getUsername(), id);

        teamDoctor.setUsername(request.getUsername().trim());

        teamDoctor.setFullName(request.getFullName().trim());

        teamDoctor.setEmail(
                normalizeOptional(request.getEmail())
        );

        teamDoctor.setPhoneNumber(
                normalizeOptional(request.getPhoneNumber())
        );

        // Preserve the existing status if none is submitted.
        if (request.getEmploymentStatus() != null) {
            teamDoctor.setEmploymentStatus(
                    request.getEmploymentStatus()
            );
        }

        teamDoctor.setProfessionalRegistrationNumber(
                normalizeOptional(
                        request.getProfessionalRegistrationNumber()
                )
        );

        // Keep the existing password unless a new one is supplied.
        if (StringUtils.hasText(request.getNewPassword())) {

            validatePassword(request.getNewPassword());

            teamDoctor.setPassword(
                    passwordEncoder.encode(request.getNewPassword())
            );
        }

        String oldImageName = teamDoctor.getImageName();

        boolean replacingImage =
                request.getImage() != null
                        && !request.getImage().isEmpty();

        if (replacingImage) {

            String newImageName = imageStorageService.store(
                    request.getImage(),
                    "teamdoctors"
            );

            teamDoctor.setImageName(newImageName);
        }

        TeamDoctor savedTeamDoctor =
                teamDoctorRepository.save(teamDoctor);

        if (replacingImage && oldImageName != null) {
            imageStorageService.delete(oldImageName);
        }

        return toDto(savedTeamDoctor);
    }

    // DELETE: Delete one team doctor by ID.
    public void deleteTeamDoctorById(Long id) {

        TeamDoctor teamDoctor = findTeamDoctor(id);
        requirePrimaryDoctor(teamDoctor);
        if (teamDoctor.getAssistantTeamDoctor() != null) {
            throw new IllegalStateException(
                    "Remove the assistant team doctor before deleting the primary team doctor."
            );
        }

        String imageName = teamDoctor.getImageName();

        teamDoctorRepository.delete(teamDoctor);

        if (imageName != null) {
            imageStorageService.delete(imageName);
        }
    }

    public void addAssistant(Long primaryDoctorId, AssistantAccountRequest request) {
        TeamDoctor primaryDoctor = findTeamDoctor(primaryDoctorId);
        requirePrimaryDoctor(primaryDoctor);
        validateAssistantRequest(request);
        if (primaryDoctor.getAssistantTeamDoctor() != null) {
            throw new IllegalStateException("This team doctor already has an assistant.");
        }
        validateUsernameAvailable(request.getUsername(), null);

        TeamDoctor assistant = new TeamDoctor();
        assistant.setUsername(request.getUsername().trim());
        assistant.setFullName(request.getFullName().trim());
        assistant.setPassword(passwordEncoder.encode(request.getPassword()));
        assistant.setRole(Role.ASSISTANT_TEAM_DOCTOR);
        assistant.setEmploymentStatus(EmploymentStatus.ACTIVE);
        assistant.setMustChangePassword(true);
        assistant.setPrimaryTeamDoctor(primaryDoctor);
        teamDoctorRepository.save(assistant);
    }

    public void deleteAssistant(Long primaryDoctorId) {
        TeamDoctor primaryDoctor = findTeamDoctor(primaryDoctorId);
        requirePrimaryDoctor(primaryDoctor);
        TeamDoctor assistant = teamDoctorRepository.findByPrimaryTeamDoctor_Id(primaryDoctorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "This team doctor does not have an assistant."
                ));
        teamDoctorRepository.delete(assistant);
    }

    // DELETE: Delete all team doctors and their stored images.
    public void deleteAllTeamDoctors() {

        List<TeamDoctor> teamDoctors =
                teamDoctorRepository.findAll();

        for (TeamDoctor teamDoctor : teamDoctors) {
            if (teamDoctor.getImageName() != null) {
                imageStorageService.delete(
                        teamDoctor.getImageName()
                );
            }
        }

        teamDoctorRepository.deleteAll();
    }

    private TeamDoctor findTeamDoctor(Long id) {
        return teamDoctorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Team doctor not found with ID: " + id
                        )
                );
    }

    private void requirePrimaryDoctor(TeamDoctor doctor) {
        if (doctor.getRole() != Role.TEAM_DOCTOR) {
            throw new IllegalArgumentException("The selected account is not a primary team doctor.");
        }
    }

    private void validateAssistantRequest(AssistantAccountRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername())
                || !StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException("Assistant username and full name are required.");
        }
        validatePassword(request.getPassword());
    }

    // Check administrators, coaches, and team doctors for duplicates.
    private void validateUsernameAvailable(
            String username,
            Long currentTeamDoctorId
    ) {

        String normalizedUsername = username.trim();

        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new IllegalArgumentException(
                    "This username is already used by another account."
            );
        }

        if (playerRepository.findByUsername(normalizedUsername).isPresent()
                || treasurerRepository.findByUsername(normalizedUsername).isPresent()
                || secretaryRepository.findByUsername(normalizedUsername).isPresent()
                || teamManagerRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new IllegalArgumentException("This username is already used by another account.");
        }

        if (coachRepository
                .findByUsername(normalizedUsername)
                .isPresent()) {

            throw new IllegalArgumentException(
                    "This username is already used by another account."
            );
        }

        var existingTeamDoctor =
                teamDoctorRepository.findByUsername(normalizedUsername);

        if (existingTeamDoctor.isPresent()
                && !Objects.equals(
                existingTeamDoctor.get().getId(),
                currentTeamDoctorId
        )) {

            throw new IllegalArgumentException(
                    "This username is already used by another account."
            );
        }
    }

    private void validateCreateRequest(
            TeamDoctorCreateRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Team doctor information is required."
            );
        }

        if (!StringUtils.hasText(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (!StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException(
                    "Team doctor's full name is required."
            );
        }

        validatePassword(request.getPassword());
    }

    private void validateUpdateRequest(
            TeamDoctorUpdateRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Team doctor update information is required."
            );
        }

        if (!StringUtils.hasText(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (!StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException(
                    "Team doctor's full name is required."
            );
        }
    }

    private void validatePassword(String password) {

        if (!StringUtils.hasText(password) || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }
    }

    private String normalizeOptional(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}