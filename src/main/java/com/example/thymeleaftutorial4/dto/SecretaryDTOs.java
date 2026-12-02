package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;

public class SecretaryDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String username;
        private String fullName;
        private String email;
        private String phoneNumber;
        private Role role;
        private EmploymentStatus employmentStatus;
        private String officeExt;
        private String imageName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Long assistantId;
        private String assistantUsername;
        private String assistantFullName;
    }

    @Data
    public static class CreateRequest {
        private String username;
        private String password;
        private String fullName;
        private String email;
        private String phoneNumber;
        private EmploymentStatus employmentStatus;
        private String officeExt;
        private MultipartFile image;
    }
}