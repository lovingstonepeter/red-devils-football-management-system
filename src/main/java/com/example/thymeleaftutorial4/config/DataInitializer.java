package com.example.thymeleaftutorial4.config;

import com.example.thymeleaftutorial4.entity.UserEntity;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner seedUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${bootstrap.admin.enabled:false}") boolean bootstrapEnabled,
            @Value("${bootstrap.admin.username:}") String username,
            @Value("${bootstrap.admin.password:}") String password) {
        return args -> {
            if (!bootstrapEnabled) {
                return;
            }
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password)
                    || password.length() < 8) {
                throw new IllegalStateException(
                        "Bootstrap administrator credentials are required when enabled, and the password must contain at least 8 characters."
                );
            }
            if (userRepository.findByRole(Role.ADMIN).isEmpty()) {
                if (userRepository.existsByUsername(username.trim())) {
                    throw new IllegalStateException(
                            "Bootstrap administrator username is already assigned to a non-administrator account."
                    );
                }
                UserEntity admin = new UserEntity();
                admin.setUsername(username.trim());
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}
