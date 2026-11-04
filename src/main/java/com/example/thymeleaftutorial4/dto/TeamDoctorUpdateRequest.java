package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class TeamDoctorUpdateRequest {

    private String username;

    private String fullName;

    private String email;

    private String phoneNumber;

    private EmploymentStatus employmentStatus;

    private String professionalRegistrationNumber;

    // Optional: replace the existing password.
    private String newPassword;

    // Optional: replace the existing image.
    private MultipartFile image;
}
