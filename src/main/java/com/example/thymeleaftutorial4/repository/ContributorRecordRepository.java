package com.example.thymeleaftutorial4.repository;

import com.example.thymeleaftutorial4.entity.ContributorRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContributorRecordRepository extends JpaRepository<ContributorRecord, Long> {
    List<ContributorRecord> findByCampaignId(Long campaignId);
}