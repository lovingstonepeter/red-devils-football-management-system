package com.example.thymeleaftutorial4.entity;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "treasurers")
@Getter
@Setter
public class Treasurer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    private String email;
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private Role role = Role.TREASURER;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

    private String financialCertNumber;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean mustChangePassword = true;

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