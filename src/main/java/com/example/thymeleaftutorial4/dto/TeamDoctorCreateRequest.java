package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class TeamDoctorCreateRequest {

    private String username;

    private String password;

    private String fullName;

    private String email;

    private String phoneNumber;

    private EmploymentStatus employmentStatus =
            EmploymentStatus.ACTIVE;

    private String professionalRegistrationNumber;

    private MultipartFile image;
}