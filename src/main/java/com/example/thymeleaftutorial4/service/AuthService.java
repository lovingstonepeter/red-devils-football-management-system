package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.LoginDTO;
import com.example.thymeleaftutorial4.dto.RegisterDTO;
import com.example.thymeleaftutorial4.entity.UserEntity;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.exception.AlreadyExistsException;
import com.example.thymeleaftutorial4.repository.UserRepository;
import com.example.thymeleaftutorial4.repository.CoachRepository;
import com.example.thymeleaftutorial4.repository.TeamDoctorRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    // Register a new spectator account.
    @Transactional
    public void register(RegisterDTO registerDTO) {

        if (registerDTO == null) {
            throw new IllegalArgumentException(
                    "Registration details are required."
            );
        }

        if (registerDTO.getUsername() == null
                || registerDTO.getUsername().isBlank()) {

            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        String username = registerDTO.getUsername().trim();

        if (username.length() < 3 || username.length() > 50) {
            throw new IllegalArgumentException(
                    "Username must contain between 3 and 50 characters."
            );
        }

        if (registerDTO.getPassword() == null
                || registerDTO.getPassword().length() < 8) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        // Check all account tables.
        boolean usernameExists =
                userRepository.findByUsername(username).isPresent()
                        || coachRepository.findByUsername(username).isPresent()
                        || teamDoctorRepository.findByUsername(username).isPresent();

        if (usernameExists) {
            throw new AlreadyExistsException(
                    "This username is already in use."
            );
        }

        UserEntity spectator = new UserEntity();

        spectator.setUsername(username);

        spectator.setPassword(
                passwordEncoder.encode(registerDTO.getPassword())
        );
        spectator.setMustChangePassword(false);

        spectator.setRole(Role.SPECTATOR);

        spectator.setActive(true);

        userRepository.save(spectator);
    }

    // Authenticate the supplied login credentials.
    public void login(LoginDTO loginDTO) {

        if (loginDTO == null
                || loginDTO.getUsername() == null
                || loginDTO.getPassword() == null) {

            throw new IllegalArgumentException(
                    "Username and password are required."
            );
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUsername().trim(),
                        loginDTO.getPassword()
                )
        );
    }
}
