package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.dto.PlayerRequest;
import com.example.thymeleaftutorial4.dto.PlayerResponse;
import com.example.thymeleaftutorial4.entity.Player;
import com.example.thymeleaftutorial4.enums.Role;
import com.example.thymeleaftutorial4.exception.AlreadyExistsException;
import com.example.thymeleaftutorial4.exception.PlayerNotFoundException;
import com.example.thymeleaftutorial4.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    // Convert Player entity into a safe response DTO
    private PlayerResponse toDto(Player player) {
        return new PlayerResponse(
                player.getId(),
                player.getFullName(),
                player.getUsername(),
                player.getJerseynumber(),
                player.getPosition(),
                player.getAvailabilityStatus(),
                player.getFitnessStatus(),
                player.isActive(),
                player.getImageName(),
                player.getCreatedAt(),
                player.getUpdatedAt()
        );
    }

    // READ ALL
    @Transactional(readOnly = true)
    public List<PlayerResponse> getAllPlayers() {
        return playerRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // READ ONE
    @Transactional(readOnly = true)
    public PlayerResponse getPlayerById(Long id) {

        Player player = playerRepository.findById(id)
                .orElseThrow(() ->
                        new PlayerNotFoundException(
                                "Player not found with ID: " + id
                        )
                );

        return toDto(player);
    }

    // CREATE
    public PlayerResponse addPlayer(PlayerRequest request) {

        String username = request.getUsername().trim();

        // Check whether username already exists
        if (playerRepository.existsByUsername(username)) {
            throw new AlreadyExistsException(
                    "This username is already registered."
            );
        }

        // Check whether jersey number already exists
        if (playerRepository.existsByJerseynumber(
                request.getJerseynumber())) {

            throw new AlreadyExistsException(
                    "This jersey number is already assigned."
            );
        }

        Player player = new Player();

        player.setFullName(request.getFullName().trim());
        player.setUsername(username);
        player.setJerseynumber(request.getJerseynumber());
        player.setPosition(request.getPosition());

        /*
         * Account provisioning:
         * Do not use one shared hardcoded password for every player.
         * We will implement a secure initial-password setup workflow
         * before deployment.
         */

        player.setPassword(passwordEncoder.encode(
                java.util.UUID.randomUUID().toString()
        ));

        player.setRole(Role.PLAYER);
        player.setMustChangePassword(true);

        // Store image only when one was submitted
        if (request.getImage() != null
                && !request.getImage().isEmpty()) {

            String imageName = imageStorageService.store(
                    request.getImage(),
                    "players"
            );

            player.setImageName(imageName);
        }

        Player savedPlayer = playerRepository.save(player);

        return toDto(savedPlayer);
    }

    // UPDATE
    public PlayerResponse updatePlayerById(
            Long id,
            PlayerRequest request) {

        Player player = playerRepository.findById(id)
                .orElseThrow(() ->
                        new PlayerNotFoundException(
                                "Player not found with ID: " + id
                        )
                );

        String username = request.getUsername().trim();

        // Check username only if it has changed
        if (!player.getUsername().equalsIgnoreCase(username)
                && playerRepository.existsByUsername(username)) {

            throw new AlreadyExistsException(
                    "This username is already registered."
            );
        }

        // Check jersey number only if it has changed
        if (!player.getJerseynumber().equals(
                request.getJerseynumber())) {

            if (playerRepository.existsByJerseynumber(
                    request.getJerseynumber())) {

                throw new AlreadyExistsException(
                        "This jersey number is already assigned."
                );
            }
        }

        player.setFullName(request.getFullName().trim());
        player.setUsername(username);
        player.setJerseynumber(request.getJerseynumber());
        player.setPosition(request.getPosition());

        String oldImageName = player.getImageName();

        boolean replacingImage =
                request.getImage() != null
                        && !request.getImage().isEmpty();

        if (replacingImage) {

            String newImageName = imageStorageService.store(
                    request.getImage(),
                    "players"
            );

            player.setImageName(newImageName);
        }

        Player savedPlayer = playerRepository.save(player);

        // Remove old image after replacement
        if (replacingImage && oldImageName != null) {
            imageStorageService.delete(oldImageName);
        }

        return toDto(savedPlayer);
    }

    // DELETE
    public void deletePlayerById(Long id) {

        Player player = playerRepository.findById(id)
                .orElseThrow(() ->
                        new PlayerNotFoundException(
                                "Player not found with ID: " + id
                        )
                );

        String imageName = player.getImageName();

        playerRepository.delete(player);

        if (imageName != null) {
            imageStorageService.delete(imageName);
        }
    }
}