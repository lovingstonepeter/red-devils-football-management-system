package com.example.thymeleaftutorial4.entity;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "teamdoctors")
@Getter
@Setter
public class TeamDoctor {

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
    private String professionalRegistrationNumber;

    @Enumerated(EnumType.STRING)
    private Role role = Role.TEAM_DOCTOR;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_team_doctor_id", unique = true)
    private TeamDoctor primaryTeamDoctor;

    @OneToOne(mappedBy = "primaryTeamDoctor", fetch = FetchType.LAZY)
    private TeamDoctor assistantTeamDoctor;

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