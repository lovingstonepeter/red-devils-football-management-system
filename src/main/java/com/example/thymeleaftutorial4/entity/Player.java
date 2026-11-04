package com.example.thymeleaftutorial4.entity;

import com.example.thymeleaftutorial4.enums.AvailabilityStatus;
import com.example.thymeleaftutorial4.enums.FitnessStatus;
import com.example.thymeleaftutorial4.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

import static com.example.thymeleaftutorial4.enums.AvailabilityStatus.UNKNOWN;
import static com.example.thymeleaftutorial4.enums.FitnessStatus.NOT_ASSESSED;

@Entity
@Table(name = "players")
@Getter
@Setter
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER; // Players act as standard view-only users

    private boolean mustChangePassword = true;

    private String fullName;
    private Integer jerseynumber;
    private String position;
    @Enumerated(EnumType.STRING)
    private AvailabilityStatus availabilityStatus=UNKNOWN;
    @Enumerated(EnumType.STRING)
    private FitnessStatus fitnessStatus=NOT_ASSESSED;
    private boolean active=true;
    private String phoneNumber;
    private String email;
    private String imageName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}