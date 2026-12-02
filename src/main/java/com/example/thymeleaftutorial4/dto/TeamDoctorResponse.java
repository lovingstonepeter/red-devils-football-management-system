package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TeamDoctorResponse {

    private Long id;

    private String username;

    private String fullName;

    private String email;

    private String phoneNumber;

    private Role role;

    private EmploymentStatus employmentStatus;

    private String professionalRegistrationNumber;

    private String imageName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long assistantId;

    private String assistantUsername;

    private String assistantFullName;
}
