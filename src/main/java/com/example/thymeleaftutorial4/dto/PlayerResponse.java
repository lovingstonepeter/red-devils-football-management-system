package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.AvailabilityStatus;
import com.example.thymeleaftutorial4.enums.FitnessStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class PlayerResponse {

    private Long id;

    private String fullname;

    private String username;

    private Integer jerseynumber;

    private String position;

    private AvailabilityStatus availabilityStatus;

    private FitnessStatus fitnessStatus;

    private boolean active;

    private String imageName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}