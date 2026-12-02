package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.entity.*;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final TreasurerRepository treasurerRepository;
    private final SecretaryRepository secretaryRepository;
    private final TeamManagerRepository teamManagerRepository;
    private final PasswordEncoder passwordEncoder;

    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }

    public void createItHandler(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        String normalizedUsername = username.trim();
        if (normalizedUsername.length() < 3 || normalizedUsername.length() > 50) {
            throw new IllegalArgumentException("Username must contain between 3 and 50 characters.");
        }
        validatePassword(password);
        if (userRepository.findByUsername(normalizedUsername).isPresent()
                || playerRepository.findByUsername(normalizedUsername).isPresent()
                || coachRepository.findByUsername(normalizedUsername).isPresent()
                || teamDoctorRepository.findByUsername(normalizedUsername).isPresent()
                || treasurerRepository.findByUsername(normalizedUsername).isPresent()
                || secretaryRepository.findByUsername(normalizedUsername).isPresent()
                || teamManagerRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new IllegalArgumentException("This username is already used by another account.");
        }

        UserEntity itHandler = new UserEntity();
        itHandler.setUsername(normalizedUsername);
        itHandler.setPassword(passwordEncoder.encode(password));
        itHandler.setRole(Role.IT_HANDLER);
        itHandler.setActive(true);
        itHandler.setMustChangePassword(true);
        userRepository.save(itHandler);
    }

    @Transactional(readOnly = true)
    public boolean requiresPasswordChange(String username) {
        String trimmed = username != null ? username.trim() : "";

        var user = userRepository.findByUsername(trimmed);
        if (user.isPresent()) return user.get().isMustChangePassword();

        var player = playerRepository.findByUsername(trimmed);
        if (player.isPresent()) return player.get().isMustChangePassword();

        var coach = coachRepository.findByUsername(trimmed);
        if (coach.isPresent()) return coach.get().isMustChangePassword();

        var doctor = teamDoctorRepository.findByUsername(trimmed);
        if (doctor.isPresent()) return doctor.get().isMustChangePassword();

        var treasurer = treasurerRepository.findByUsername(trimmed);
        if (treasurer.isPresent()) return treasurer.get().isMustChangePassword();

        var secretary = secretaryRepository.findByUsername(trimmed);
        if (secretary.isPresent()) return secretary.get().isMustChangePassword();

        var manager = teamManagerRepository.findByUsername(trimmed);
        if (manager.isPresent()) return manager.get().isMustChangePassword();

        return false;
    }

    public void updatePassword(String username, String currentPassword, String newPassword) {
        validatePassword(newPassword);
        String trimmed = username != null ? username.trim() : "";

        var userOpt = userRepository.findByUsername(trimmed);
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setMustChangePassword(false);
            userRepository.save(user);
            return;
        }

        var playerOpt = playerRepository.findByUsername(trimmed);
        if (playerOpt.isPresent()) {
            Player player = playerOpt.get();
            if (!passwordEncoder.matches(currentPassword, player.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            player.setPassword(passwordEncoder.encode(newPassword));
            player.setMustChangePassword(false);
            playerRepository.save(player);
            return;
        }

        var coachOpt = coachRepository.findByUsername(trimmed);
        if (coachOpt.isPresent()) {
            Coach coach = coachOpt.get();
            if (!passwordEncoder.matches(currentPassword, coach.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            coach.setPassword(passwordEncoder.encode(newPassword));
            coach.setMustChangePassword(false);
            coachRepository.save(coach);
            return;
        }

        var doctorOpt = teamDoctorRepository.findByUsername(trimmed);
        if (doctorOpt.isPresent()) {
            TeamDoctor doctor = doctorOpt.get();
            if (!passwordEncoder.matches(currentPassword, doctor.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            doctor.setPassword(passwordEncoder.encode(newPassword));
            doctor.setMustChangePassword(false);
            teamDoctorRepository.save(doctor);
            return;
        }

        var treasurerOpt = treasurerRepository.findByUsername(trimmed);
        if (treasurerOpt.isPresent()) {
            Treasurer treasurer = treasurerOpt.get();
            if (!passwordEncoder.matches(currentPassword, treasurer.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            treasurer.setPassword(passwordEncoder.encode(newPassword));
            treasurer.setMustChangePassword(false);
            treasurerRepository.save(treasurer);
            return;
        }

        var secretaryOpt = secretaryRepository.findByUsername(trimmed);
        if (secretaryOpt.isPresent()) {
            Secretary secretary = secretaryOpt.get();
            if (!passwordEncoder.matches(currentPassword, secretary.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            secretary.setPassword(passwordEncoder.encode(newPassword));
            secretary.setMustChangePassword(false);
            secretaryRepository.save(secretary);
            return;
        }

        var managerOpt = teamManagerRepository.findByUsername(trimmed);
        if (managerOpt.isPresent()) {
            TeamManager manager = managerOpt.get();
            if (!passwordEncoder.matches(currentPassword, manager.getPassword())) {
                throw new IllegalArgumentException("Current password provided is incorrect.");
            }
            manager.setPassword(passwordEncoder.encode(newPassword));
            manager.setMustChangePassword(false);
            teamManagerRepository.save(manager);
            return;
        }

        throw new IllegalArgumentException("User account not found.");
    }

    public void resetPasswordByUsername(String username, String newPassword) {
        validatePassword(newPassword);
        String trimmed = username != null ? username.trim() : "";
        String encodedPassword = passwordEncoder.encode(newPassword);

        var userOpt = userRepository.findByUsername(trimmed);
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            user.setPassword(encodedPassword);
            user.setMustChangePassword(true);
            userRepository.save(user);
            return;
        }

        var playerOpt = playerRepository.findByUsername(trimmed);
        if (playerOpt.isPresent()) {
            Player player = playerOpt.get();
            player.setPassword(encodedPassword);
            player.setMustChangePassword(true);
            playerRepository.save(player);
            return;
        }

        var coachOpt = coachRepository.findByUsername(trimmed);
        if (coachOpt.isPresent()) {
            Coach coach = coachOpt.get();
            coach.setPassword(encodedPassword);
            coach.setMustChangePassword(true);
            coachRepository.save(coach);
            return;
        }

        var doctorOpt = teamDoctorRepository.findByUsername(trimmed);
        if (doctorOpt.isPresent()) {
            TeamDoctor doctor = doctorOpt.get();
            doctor.setPassword(encodedPassword);
            doctor.setMustChangePassword(true);
            teamDoctorRepository.save(doctor);
            return;
        }

        var treasurerOpt = treasurerRepository.findByUsername(trimmed);
        if (treasurerOpt.isPresent()) {
            Treasurer treasurer = treasurerOpt.get();
            treasurer.setPassword(encodedPassword);
            treasurer.setMustChangePassword(true);
            treasurerRepository.save(treasurer);
            return;
        }

        var secretaryOpt = secretaryRepository.findByUsername(trimmed);
        if (secretaryOpt.isPresent()) {
            Secretary secretary = secretaryOpt.get();
            secretary.setPassword(encodedPassword);
            secretary.setMustChangePassword(true);
            secretaryRepository.save(secretary);
            return;
        }

        var managerOpt = teamManagerRepository.findByUsername(trimmed);
        if (managerOpt.isPresent()) {
            TeamManager manager = managerOpt.get();
            manager.setPassword(encodedPassword);
            manager.setMustChangePassword(true);
            teamManagerRepository.save(manager);
            return;
        }

        throw new IllegalArgumentException("User account not found: " + username);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
    }
}