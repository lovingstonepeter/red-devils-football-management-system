package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class CoachCreateRequest {
    @NotBlank(message = "Username is required")
    private String username;
    @NotBlank(message = "password is required")
    private String password;
    @NotBlank(message = "fullName is required")
    private String fullName;
    @NotBlank(message = "email is required")
    private String email;
    @NotBlank(message = "phoneNumber is required")
    private String phoneNumber;

    private EmploymentStatus employmentStatus =
            EmploymentStatus.ACTIVE;

    private String specialization;

    private MultipartFile image;
}
