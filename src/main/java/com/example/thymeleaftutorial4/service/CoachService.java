package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.CoachCreateRequest;
import com.example.thymeleaftutorial4.dto.CoachResponse;
import com.example.thymeleaftutorial4.dto.CoachUpdateRequest;
import com.example.thymeleaftutorial4.entity.Coach;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;
import com.example.thymeleaftutorial4.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CoachService {

    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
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
                coach.getUpdatedAt()
        );
    }

    // READ: Fetch all coaches.
    public List<CoachResponse> getAllCoaches() {
        return coachRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // READ: Fetch one coach.
    public CoachResponse getCoachById(Long id) {
        Coach coach = findCoach(id);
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

        String imageName = coach.getImageName();

        coachRepository.delete(coach);

        if (imageName != null) {
            imageStorageService.delete(imageName);
        }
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
