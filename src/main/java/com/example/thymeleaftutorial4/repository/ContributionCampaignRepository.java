package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.ContributionCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ContributionCampaignRepository extends JpaRepository<ContributionCampaign, Long> {
    Optional<ContributionCampaign> findByTitle(String title);
    boolean existsByTitle(String title);
}