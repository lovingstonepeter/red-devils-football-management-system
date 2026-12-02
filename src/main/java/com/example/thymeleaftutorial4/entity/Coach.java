package com.example.thymeleaftutorial4.entity;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "coaches")
@Getter
@Setter
public class Coach {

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
    private String specialization;

    @Enumerated(EnumType.STRING)
    private Role role = Role.COACH;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_coach_id", unique = true)
    private Coach primaryCoach;

    @OneToOne(mappedBy = "primaryCoach", fetch = FetchType.LAZY)
    private Coach assistantCoach;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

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