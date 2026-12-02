package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.SecretaryDTOs.*;
import com.example.thymeleaftutorial4.dto.AssistantAccountRequest;
import com.example.thymeleaftutorial4.entity.Secretary;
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
public class SecretaryService {

    private final SecretaryRepository secretaryRepository;
    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final PlayerRepository playerRepository;
    private final TreasurerRepository treasurerRepository;
    private final TeamManagerRepository teamManagerRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    private Response toDto(Secretary s) {
        return new Response(
                s.getId(), s.getUsername(), s.getFullName(), s.getEmail(),
                s.getPhoneNumber(), s.getRole(), s.getEmploymentStatus(),
                s.getOfficeExt(), s.getImageName(),
                s.getCreatedAt(), s.getUpdatedAt(),
                s.getAssistantSecretary() != null ? s.getAssistantSecretary().getId() : null,
                s.getAssistantSecretary() != null ? s.getAssistantSecretary().getUsername() : null,
                s.getAssistantSecretary() != null ? s.getAssistantSecretary().getFullName() : null
        );
    }

    public List<Response> getAllSecretaries() {
        return secretaryRepository.findByRole(Role.SECRETARY).stream().map(this::toDto).toList();
    }

    public Response addSecretary(CreateRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername())
                || !StringUtils.hasText(request.getFullName())
                || !StringUtils.hasText(request.getPassword())) {
            throw new IllegalArgumentException("Username, full name, and password are required.");
        }
        validatePassword(request.getPassword());
        validateUsernameAvailable(request.getUsername());

        Secretary secretary = new Secretary();
        secretary.setUsername(request.getUsername().trim());
        secretary.setFullName(request.getFullName().trim());
        secretary.setEmail(request.getEmail());
        secretary.setPhoneNumber(request.getPhoneNumber());
        secretary.setOfficeExt(request.getOfficeExt());
        secretary.setEmploymentStatus(request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE);
        secretary.setPassword(passwordEncoder.encode(request.getPassword()));
        secretary.setMustChangePassword(true);

        String imageName = imageStorageService.store(request.getImage(), "secretaries");
        secretary.setImageName(imageName);

        return toDto(secretaryRepository.save(secretary));
    }

    public void addAssistant(Long primarySecretaryId, AssistantAccountRequest request) {
        Secretary primary = findSecretary(primarySecretaryId);
        requirePrimarySecretary(primary);
        validateAssistantRequest(request);
        if (primary.getAssistantSecretary() != null) {
            throw new IllegalStateException("This secretary already has an assistant.");
        }
        validateUsernameAvailable(request.getUsername());
        Secretary assistant = new Secretary();
        assistant.setUsername(request.getUsername().trim());
        assistant.setFullName(request.getFullName().trim());
        assistant.setPassword(passwordEncoder.encode(request.getPassword()));
        assistant.setRole(Role.ASSISTANT_SECRETARY);
        assistant.setEmploymentStatus(EmploymentStatus.ACTIVE);
        assistant.setMustChangePassword(true);
        assistant.setPrimarySecretary(primary);
        secretaryRepository.save(assistant);
    }

    public void deleteAssistant(Long primarySecretaryId) {
        Secretary primary = findSecretary(primarySecretaryId);
        requirePrimarySecretary(primary);
        Secretary assistant = secretaryRepository.findByPrimarySecretary_Id(primarySecretaryId)
                .orElseThrow(() -> new IllegalArgumentException("This secretary does not have an assistant."));
        secretaryRepository.delete(assistant);
    }

    public void deleteSecretaryById(Long id) {
        Secretary s = findSecretary(id);
        requirePrimarySecretary(s);
        if (s.getAssistantSecretary() != null) {
            throw new IllegalStateException("Remove the assistant secretary before deleting the primary secretary.");
        }
        if (s.getImageName() != null) imageStorageService.delete(s.getImageName());
        secretaryRepository.delete(s);
    }

    private void validateUsernameAvailable(String username) {
        String norm = username.trim();
        if (userRepository.findByUsername(norm).isPresent() ||
                coachRepository.findByUsername(norm).isPresent() ||
                teamDoctorRepository.findByUsername(norm).isPresent() ||
                playerRepository.findByUsername(norm).isPresent() ||
                treasurerRepository.findByUsername(norm).isPresent() ||
                teamManagerRepository.findByUsername(norm).isPresent() ||
                secretaryRepository.findByUsername(norm).isPresent()) {
            throw new IllegalArgumentException("Username is already taken by another account.");
        }
    }

    private Secretary findSecretary(Long id) {
        return secretaryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Secretary not found with ID: " + id));
    }

    private void requirePrimarySecretary(Secretary secretary) {
        if (secretary.getRole() != Role.SECRETARY) {
            throw new IllegalArgumentException("The selected account is not a primary secretary.");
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