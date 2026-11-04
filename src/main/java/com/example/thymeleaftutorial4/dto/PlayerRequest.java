package com.example.thymeleaftutorial4.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class PlayerRequest {

    @NotBlank(message = "Player's full name is required.")
    @Size(min = 3, max = 100,
            message = "Full name must be between 3 and 100 characters.")
    private String fullName;

    @NotBlank(message = "Username is required.")
    @Size(min = 3, max = 30,
            message = "Username must be between 3 and 30 characters.")
    private String username;

    @NotNull(message = "Jersey number is required.")
    @Min(value = 1, message = "Jersey number must be at least 1.")
    private Integer jerseynumber;

    @NotBlank(message = "Player position is required.")
    private String position;

    private MultipartFile image;
}