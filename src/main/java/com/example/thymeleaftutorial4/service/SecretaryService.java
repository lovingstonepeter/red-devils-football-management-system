package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.SecretaryDTOs.*;
import com.example.thymeleaftutorial4.entity.Secretary;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SecretaryService {

    private final SecretaryRepository secretaryRepository;
    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    private Response toDto(Secretary s) {
        return new Response(
                s.getId(), s.getUsername(), s.getFullName(), s.getEmail(),
                s.getPhoneNumber(), s.getRole(), s.getEmploymentStatus(),
                s.getOfficeExt(), s.getImageName(),
                s.getCreatedAt(), s.getUpdatedAt()
        );
    }

    public List<Response> getAllSecretaries() {
        return secretaryRepository.findAll().stream().map(this::toDto).toList();
    }

    public Response addSecretary(CreateRequest request) {
        validateUsernameAvailable(request.getUsername());

        Secretary secretary = new Secretary();
        secretary.setUsername(request.getUsername().trim());
        secretary.setFullName(request.getFullName().trim());
        secretary.setEmail(request.getEmail());
        secretary.setPhoneNumber(request.getPhoneNumber());
        secretary.setOfficeExt(request.getOfficeExt());
        secretary.setEmploymentStatus(request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE);
        secretary.setPassword(passwordEncoder.encode(StringUtils.hasText(request.getPassword()) ? request.getPassword() : "RedDevils2026!"));

        String imageName = imageStorageService.store(request.getImage(), "secretaries");
        secretary.setImageName(imageName);

        return toDto(secretaryRepository.save(secretary));
    }

    public void deleteSecretaryById(Long id) {
        Secretary s = secretaryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Secretary not found with ID: " + id));
        if (s.getImageName() != null) imageStorageService.delete(s.getImageName());
        secretaryRepository.delete(s);
    }

    private void validateUsernameAvailable(String username) {
        String norm = username.trim();
        if (userRepository.findByUsername(norm).isPresent() ||
                coachRepository.findByUsername(norm).isPresent() ||
                teamDoctorRepository.findByUsername(norm).isPresent() ||
                secretaryRepository.findByUsername(norm).isPresent()) {
            throw new IllegalArgumentException("Username is already taken by another account.");
        }
    }
}