package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.TreasurerDTOs.*;
import com.example.thymeleaftutorial4.entity.Treasurer;
import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TreasurerService {

    private final TreasurerRepository treasurerRepository;
    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final PlayerRepository playerRepository;
    private final SecretaryRepository secretaryRepository;
    private final TeamManagerRepository teamManagerRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    private Response toDto(Treasurer t) {
        return new Response(
                t.getId(), t.getUsername(), t.getFullName(), t.getEmail(),
                t.getPhoneNumber(), t.getRole(), t.getEmploymentStatus(),
                t.getFinancialCertNumber(), t.getImageName(),
                t.getCreatedAt(), t.getUpdatedAt()
        );
    }

    public List<Response> getAllTreasurers() {
        return treasurerRepository.findAll().stream().map(this::toDto).toList();
    }

    public Response addTreasurer(CreateRequest request) {
        if (treasurerRepository.count() > 0) {
            throw new IllegalStateException("Only one Treasurer may be registered.");
        }
        if (request == null || !StringUtils.hasText(request.getUsername())
                || !StringUtils.hasText(request.getFullName())
                || !StringUtils.hasText(request.getPassword())) {
            throw new IllegalArgumentException("Username, full name, and password are required.");
        }
        if (request.getPassword().length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
        validateUsernameAvailable(request.getUsername());

        Treasurer treasurer = new Treasurer();
        treasurer.setUsername(request.getUsername().trim());
        treasurer.setFullName(request.getFullName().trim());
        treasurer.setEmail(request.getEmail());
        treasurer.setPhoneNumber(request.getPhoneNumber());
        treasurer.setFinancialCertNumber(request.getFinancialCertNumber());
        treasurer.setEmploymentStatus(request.getEmploymentStatus() != null ? request.getEmploymentStatus() : EmploymentStatus.ACTIVE);
        treasurer.setPassword(passwordEncoder.encode(request.getPassword()));
        treasurer.setMustChangePassword(true);

        String imageName = imageStorageService.store(request.getImage(), "treasurers");
        treasurer.setImageName(imageName);

        return toDto(treasurerRepository.save(treasurer));
    }

    public void deleteTreasurerById(Long id) {
        Treasurer t = treasurerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Treasurer not found with ID: " + id));
        if (t.getImageName() != null) imageStorageService.delete(t.getImageName());
        treasurerRepository.delete(t);
    }

    private void validateUsernameAvailable(String username) {
        String norm = username.trim();
        if (userRepository.findByUsername(norm).isPresent() ||
                coachRepository.findByUsername(norm).isPresent() ||
                teamDoctorRepository.findByUsername(norm).isPresent() ||
                playerRepository.findByUsername(norm).isPresent() ||
                secretaryRepository.findByUsername(norm).isPresent() ||
                teamManagerRepository.findByUsername(norm).isPresent() ||
                treasurerRepository.findByUsername(norm).isPresent()) {
            throw new IllegalArgumentException("Username is already taken by another account.");
        }
    }
}