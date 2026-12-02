package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.CoachCreateRequest;
import com.example.thymeleaftutorial4.dto.CoachResponse;
import com.example.thymeleaftutorial4.dto.CoachUpdateRequest;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.entity.Coach;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.PlayerRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;
import com.example.thymeleaftutorial4.repository.TreasurerRepository;
import com.example.thymeleaftutorial4.repository.SecretaryRepository;
import com.example.thymeleaftutorial4.repository.TeamManagerRepository;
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
public class CoachService {

    private final CoachRepository coachRepository;
    private final PlayerRepository playerRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final TreasurerRepository treasurerRepository;
    private final SecretaryRepository secretaryRepository;
    private final TeamManagerRepository teamManagerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    // Convert Entity -> Response DTO.
    // Never return the password hash.
    private CoachResponse toDto(Coach coach) {
        return new CoachResponse(
                coach.getId(),
                coach.getUsername(),
                coach.getFullName(),
                coach.getEmail(),
                coach.getPhoneNumber(),
                coach.getRole(),
                coach.getEmploymentStatus(),
                coach.getSpecialization(),
                coach.getImageName(),
                coach.getCreatedAt(),
                coach.getUpdatedAt(),
                coach.getAssistantCoach() != null ? coach.getAssistantCoach().getId() : null,
                coach.getAssistantCoach() != null ? coach.getAssistantCoach().getUsername() : null,
                coach.getAssistantCoach() != null ? coach.getAssistantCoach().getFullName() : null
        );
    }

    // READ: Fetch all coaches.
    @Transactional(readOnly = true)
    public List<CoachResponse> getAllCoaches() {
        return coachRepository.findByRole(Role.COACH)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // READ: Fetch one coach.
    public CoachResponse getCoachById(Long id) {
        Coach coach = findCoach(id);
        requirePrimaryCoach(coach);
        return toDto(coach);
    }

    // CREATE: Add a coach.
    public CoachResponse addCoach(CoachCreateRequest request) {

        validateCreateRequest(request);
        validateUsernameAvailable(request.getUsername(), null);

        Coach coach = new Coach();

        coach.setUsername(request.getUsername().trim());
        coach.setFullName(request.getFullName().trim());

        coach.setEmail(normalizeOptional(request.getEmail()));
        coach.setPhoneNumber(
                normalizeOptional(request.getPhoneNumber())
        );

        coach.setEmploymentStatus(
                request.getEmploymentStatus() != null
                        ? request.getEmploymentStatus()
                        : EmploymentStatus.ACTIVE
        );

        coach.setSpecialization(
                normalizeOptional(request.getSpecialization())
        );

        // Encode the raw password exactly once.
        coach.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        coach.setMustChangePassword(true);

        String imageName = imageStorageService.store(
                request.getImage(),
                "coaches"
        );

        coach.setImageName(imageName);

        Coach savedCoach = coachRepository.save(coach);

        return toDto(savedCoach);
    }

    // UPDATE: Update a coach by ID.
    public CoachResponse updateCoachById(
            Long id,
            CoachUpdateRequest request
    ) {

        validateUpdateRequest(request);

        Coach coach = findCoach(id);
        requirePrimaryCoach(coach);

        validateUsernameAvailable(request.getUsername(), id);

        coach.setUsername(request.getUsername().trim());
        coach.setFullName(request.getFullName().trim());

        coach.setEmail(normalizeOptional(request.getEmail()));
        coach.setPhoneNumber(
                normalizeOptional(request.getPhoneNumber())
        );

        // Preserve the current status if no new value is submitted.
        if (request.getEmploymentStatus() != null) {
            coach.setEmploymentStatus(
                    request.getEmploymentStatus()
            );
        }

        coach.setSpecialization(
                normalizeOptional(request.getSpecialization())
        );

        // Change the password only when a new password is supplied.
        if (StringUtils.hasText(request.getNewPassword())) {

            validatePassword(request.getNewPassword());

            coach.setPassword(
                    passwordEncoder.encode(request.getNewPassword())
            );
        }

        String oldImageName = coach.getImageName();

        boolean replacingImage =
                request.getImage() != null
                        && !request.getImage().isEmpty();

        if (replacingImage) {

            String newImageName = imageStorageService.store(
                    request.getImage(),
                    "coaches"
            );

            coach.setImageName(newImageName);
        }

        Coach savedCoach = coachRepository.save(coach);

        if (replacingImage && oldImageName != null) {
            imageStorageService.delete(oldImageName);
        }

        return toDto(savedCoach);
    }

    // DELETE: Delete one coach by ID.
    public void deleteCoachById(Long id) {

        Coach coach = findCoach(id);
        requirePrimaryCoach(coach);

        if (coach.getAssistantCoach() != null) {
            throw new IllegalStateException(
                    "Remove the assistant coach before deleting the primary coach."
            );
        }

        String imageName = coach.getImageName();

        coachRepository.delete(coach);

        if (imageName != null) {
            imageStorageService.delete(imageName);
        }

    }

    public void addAssistant(Long primaryCoachId, AssistantAccountRequest request) {
        Coach primaryCoach = findCoach(primaryCoachId);
        requirePrimaryCoach(primaryCoach);
        validateAssistantRequest(request);

        if (primaryCoach.getAssistantCoach() != null) {
            throw new IllegalStateException("This coach already has an assistant.");
        }

        validateUsernameAvailable(request.getUsername(), null);

        Coach assistant = new Coach();
        assistant.setUsername(request.getUsername().trim());
        assistant.setFullName(request.getFullName().trim());
        assistant.setPassword(passwordEncoder.encode(request.getPassword()));
        assistant.setRole(Role.ASSISTANT_COACH);
        assistant.setEmploymentStatus(EmploymentStatus.ACTIVE);
        assistant.setMustChangePassword(true);
        assistant.setPrimaryCoach(primaryCoach);
        coachRepository.save(assistant);
    }

    public void deleteAssistant(Long primaryCoachId) {
        Coach primaryCoach = findCoach(primaryCoachId);
        requirePrimaryCoach(primaryCoach);

        Coach assistant = coachRepository.findByPrimaryCoach_Id(primaryCoachId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "This coach does not have an assistant."
                ));
        coachRepository.delete(assistant);
    }

    // DELETE: Delete all coaches and their stored images.
    public void deleteAllCoaches() {

        List<Coach> coaches = coachRepository.findAll();

        for (Coach coach : coaches) {
            if (coach.getImageName() != null) {
                imageStorageService.delete(coach.getImageName());
            }
        }

        coachRepository.deleteAll();
    }

    private Coach findCoach(Long id) {
        return coachRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Coach not found with ID: " + id
                        )
                );
    }

    private void requirePrimaryCoach(Coach coach) {
        if (coach.getRole() != Role.COACH) {
            throw new IllegalArgumentException(
                    "The selected account is not a primary coach."
            );
        }
    }

    private void validateAssistantRequest(AssistantAccountRequest request) {
        if (request == null
                || !StringUtils.hasText(request.getUsername())
                || !StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException(
                    "Assistant username and full name are required."
            );
        }
        validatePassword(request.getPassword());
    }

    // Check all three account tables for a duplicate username.
    private void validateUsernameAvailable(
            String username,
            Long currentCoachId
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

        if (teamDoctorRepository
                .findByUsername(normalizedUsername)
                .isPresent()) {

            throw new IllegalArgumentException(
                    "This username is already used by another account."
            );
        }

        var existingCoach =
                coachRepository.findByUsername(normalizedUsername);

        if (existingCoach.isPresent()
                && !Objects.equals(
                existingCoach.get().getId(),
                currentCoachId
        )) {

            throw new IllegalArgumentException(
                    "This username is already used by another account."
            );
        }
    }

    private void validateCreateRequest(CoachCreateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Coach information is required."
            );
        }

        if (!StringUtils.hasText(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (!StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException(
                    "Coach full name is required."
            );
        }

        validatePassword(request.getPassword());
    }

    private void validateUpdateRequest(CoachUpdateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Coach update information is required."
            );
        }

        if (!StringUtils.hasText(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (!StringUtils.hasText(request.getFullName())) {
            throw new IllegalArgumentException(
                    "Coach full name is required."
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
