package com.example.thymeleaftutorial4.entity;

import com.example.thymeleaftutorial4.enums.EmploymentStatus;
import com.example.thymeleaftutorial4.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "team_managers")
@Getter
@Setter
public class TeamManager {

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
    private Role role = Role.TEAM_MANAGER;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_team_manager_id", unique = true)
    private TeamManager primaryTeamManager;

    @OneToOne(mappedBy = "primaryTeamManager", fetch = FetchType.LAZY)
    private TeamManager assistantTeamManager;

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