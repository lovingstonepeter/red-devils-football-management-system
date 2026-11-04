package com.example.thymeleaftutorial4.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "contributor_records")
@Getter
@Setter
public class ContributorRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String contributorName;

    @Column(nullable = false)
    private Double amount;

    private String phoneNumber;

    private String paymentMethod; // e.g., Cash, M-Pesa, Bank Transfer

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private ContributionCampaign campaign;

    private LocalDateTime contributedAt;

    @PrePersist
    protected void onCreate() {
        this.contributedAt = LocalDateTime.now();
    }
}